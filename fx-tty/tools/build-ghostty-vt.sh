#!/usr/bin/env bash
#
# 从 Ghostty 官网发布包构建/安装 libghostty-vt，并复制到 fx-tty 的资源目录。
#
# 用法：
#   ./fx-tty/tools/build-ghostty-vt.sh
#
# 可选环境变量：
#   VERSION               libghostty-vt 版本，默认 1.1.0
#   ZIG                   Zig 0.17.x 可执行文件路径；未设置时自动下载
#   GHOSTTY_BUILD_DIR     构建工作目录，默认 fx-tty/target/ghostty-build
#   DEST_DIR              产物输出目录，默认 fx-tty/src/main/resources/ghostty
#   TARGETS               只构建指定平台，空格分隔，例如 "linux-aarch64 windows-x86_64"
#   BUILD_WINDOWS_FROM_SOURCE=1
#                         Windows 也用 Zig 从源码交叉编译（默认直接使用官网预编译 DLL）
#
# 官方发布目录：https://release.files.ghostty.org/libghostty-vt/$VERSION/
# 源码包自带 LIB_VERSION，不需要 -Demit-lib-vt；依赖包通过 --system 离线提供。
#
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="${VERSION:-1.1.0}"
BASE_URL="https://release.files.ghostty.org/libghostty-vt/$VERSION"
RESOURCES="${DEST_DIR:-$ROOT/src/main/resources/ghostty}"
WORK="${GHOSTTY_BUILD_DIR:-$ROOT/target/ghostty-build}"
ZIG_VERSION="0.17.1"

mkdir -p "$WORK/tools" "$WORK/out" "$WORK/logs"

host_os="$(uname -s)"
host_arch="$(uname -m)"
case "$host_os" in
  Darwin) host_triple_os="macos" ;;
  Linux)  host_triple_os="linux" ;;
  MINGW*|MSYS*|CYGWIN*) host_triple_os="windows" ;;
  *)
    echo "error: 未知主机系统: $host_os" >&2
    exit 1
    ;;
esac
case "$host_arch" in
  arm64|aarch64) host_triple_arch="aarch64" ;;
  x86_64|amd64)  host_triple_arch="x86_64" ;;
  *)
    echo "error: 不支持的主机架构: $host_arch" >&2
    exit 1
    ;;
esac

if command -v sha256sum >/dev/null 2>&1; then
  sha256_cmd=(sha256sum)
else
  sha256_cmd=(shasum -a 256)
fi

echo "==> 下载并校验官网 $VERSION 发布文件"
( cd "$WORK" && curl -fL --retry 3 -o "SHA256SUMS-$VERSION" "$BASE_URL/SHA256SUMS" )
files=(
  "libghostty-vt-$VERSION.tar.gz"
  "libghostty-vt-$VERSION-deps.tar.gz"
  "ghostty-vt-$VERSION-x86_64-windows-gnu.zip"
  "ghostty-vt-$VERSION-aarch64-windows-gnu.zip"
)
for f in "${files[@]}"; do
  [[ -f "$WORK/$f" ]] || ( cd "$WORK" && curl -fL --retry 3 -o "$f" "$BASE_URL/$f" )
  (
    cd "$WORK"
    expected="$(awk -v name="$f" '$2 == name { print $1 }' "SHA256SUMS-$VERSION")"
    actual="$("${sha256_cmd[@]}" "$f" | awk '{ print $1 }')"
    [[ -n "$expected" && "$expected" == "$actual" ]] || {
      echo "error: SHA256 校验失败: $f (expected=$expected actual=$actual)" >&2
      exit 1
    }
    echo "$f: OK"
  )
done

SRC="$WORK/libghostty-vt-$VERSION"
DEPS="$WORK/libghostty-vt-$VERSION-deps"
[[ -f "$SRC/build.zig" ]] || tar -xzf "$WORK/libghostty-vt-$VERSION.tar.gz" -C "$WORK"
[[ -d "$DEPS" ]] || tar -xzf "$WORK/libghostty-vt-$VERSION-deps.tar.gz" -C "$WORK"

if [[ -z "${ZIG:-}" ]]; then
  case "$host_triple_os" in
    windows) zig_pkg="zig-$host_triple_arch-windows-$ZIG_VERSION.zip" ;;
    *)       zig_pkg="zig-$host_triple_arch-$host_triple_os-$ZIG_VERSION.tar.xz" ;;
  esac
  zig_dir="$WORK/tools/zig-$host_triple_arch-$host_triple_os-$ZIG_VERSION"
  if [[ ! -x "$zig_dir/zig" && ! -x "$zig_dir/zig.exe" ]]; then
    echo "==> 下载 Zig $ZIG_VERSION ($host_triple_arch-$host_triple_os)"
    curl -fL --retry 3 -o "$WORK/tools/$zig_pkg" "https://ziglang.org/download/$ZIG_VERSION/$zig_pkg"
    if [[ "$zig_pkg" == *.zip ]]; then
      python3 -c "import zipfile,sys; zipfile.ZipFile(sys.argv[1]).extractall(sys.argv[2])" "$WORK/tools/$zig_pkg" "$WORK/tools"
    else
      tar -xf "$WORK/tools/$zig_pkg" -C "$WORK/tools"
    fi
  fi
  ZIG="$zig_dir/zig"
  [[ -x "$ZIG" ]] || ZIG="$zig_dir/zig.exe"
fi
"$ZIG" version >/dev/null || { echo "error: Zig 不可用: $ZIG" >&2; exit 1; }

targets=(
  "linux-x86_64|x86_64-linux-gnu|lib/libghostty-vt.so.$VERSION|so|source"
  "linux-aarch64|aarch64-linux-gnu|lib/libghostty-vt.so.$VERSION|so|source"
  "macos-x86_64|x86_64-macos|lib/libghostty-vt.$VERSION.dylib|dylib|source"
  "macos-aarch64|aarch64-macos|lib/libghostty-vt.$VERSION.dylib|dylib|source"
  "windows-x86_64|x86_64-windows-gnu|bin/ghostty-vt.dll|dll|prebuilt"
  "windows-aarch64|aarch64-windows-gnu|bin/ghostty-vt.dll|dll|prebuilt"
)

selected="${TARGETS:-}"
for entry in "${targets[@]}"; do
  IFS='|' read -r id triple library ext origin <<< "$entry"
  if [[ -n "$selected" && " $selected " != *" $id "* ]]; then
    continue
  fi
  if [[ "$origin" == "prebuilt" && "${BUILD_WINDOWS_FROM_SOURCE:-0}" != "1" ]]; then
    echo "==> 安装官网预编译 DLL: $id"
    zip="$WORK/ghostty-vt-$VERSION-$triple.zip"
    python3 - "$zip" "$id" "$RESOURCES" "$library" "$ext" <<'PY'
import os, sys, zipfile, shutil
archive, target, resources, member_suffix, ext = sys.argv[1:6]
with zipfile.ZipFile(archive) as z:
    member = next(n for n in z.namelist() if n.endswith('/' + member_suffix))
    dst = os.path.join(resources, target, f'libghostty-vt-{target}.{ext}')
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with z.open(member) as src, open(dst, 'wb') as out:
        shutil.copyfileobj(src, out)
    print('    ->', dst)
PY
    continue
  fi

  echo "==> 从源码构建 $id ($triple)"
  # 不要用 MSYS 风格的 /c/... 覆盖 ZIG_*_CACHE_DIR：Zig 的子编译进程在 Windows
  # 上无法识别该路径，会以 AccessDenied 失败。让它使用 %LOCALAPPDATA%/zig 默认缓存。
  build_status=0
  for attempt in 1 2 3; do
    ( cd "$SRC" && \
        "$ZIG" build \
          --prefix "$WORK/out/$id" \
          --system "$DEPS" \
          -Dtarget="$triple" \
          -Doptimize=ReleaseFast \
          -Dstrip=true ) > "$WORK/logs/$id.log" 2>&1 || build_status=$?
    # Windows 上偶发 AccessDenied（杀软/文件句柄竞争），重建通常即可恢复。
    if [[ $build_status -eq 0 ]] || ! grep -q 'AccessDenied' "$WORK/logs/$id.log"; then
      break
    fi
    echo "    检测到 AccessDenied，重试构建 ($attempt/3)"
    build_status=0
  done

  library_name="$(basename "$library")"
  if [[ $build_status -ne 0 ]]; then
    # Windows 未开开发者模式时，install 阶段创建 SONAME 符号链接会失败，但库已经编译完成。
    # .zig-cache/o 下可能同时存在多个架构的同名产物，必须按 ELF/Mach-O 架构头精确匹配，
    # 不能用 `find | head -1`（否则 aarch64 会误取 x86_64 的 .so）。
    source_library="$(python3 - "$SRC/.zig-cache/o" "$library_name" "$id" <<'PY'
import os, struct, sys
cache_dir, library_name, target_id = sys.argv[1:4]
expected = {
    'linux-x86_64': ('elf', 0x3e), 'linux-aarch64': ('elf', 0xb7),
    'macos-x86_64': ('macho', 0x01000007), 'macos-aarch64': ('macho', 0x0100000c),
    'windows-x86_64': ('pe', 0x8664), 'windows-aarch64': ('pe', 0xaa64),
}[target_id]
for root, _, files in os.walk(cache_dir):
    if library_name not in files:
        continue
    path = os.path.join(root, library_name)
    with open(path, 'rb') as f:
        head = f.read(512)
    kind, machine = None, None
    if head[:4] == b'\x7fELF':
        kind, machine = 'elf', struct.unpack_from('<H', head, 18)[0]
    elif head[:4] in (b'\xcf\xfa\xed\xfe', b'\xce\xfa\xed\xfe'):
        kind, machine = 'macho', struct.unpack_from('<I', head, 4)[0]
    elif head[:2] == b'MZ':
        pe = struct.unpack_from('<I', head, 0x3c)[0]
        kind, machine = 'pe', struct.unpack_from('<H', head, pe + 4)[0]
    if (kind, machine) == expected:
        print(path.replace('\\', '/'))
        break
PY
)"
    if ! grep -q 'PermissionDenied' "$WORK/logs/$id.log" || [[ -z "$source_library" ]]; then
      echo "error: $id 构建失败，日志: $WORK/logs/$id.log" >&2
      tail -30 "$WORK/logs/$id.log" >&2
      exit 1
    fi
    echo "    注：install 阶段符号链接失败（Windows 权限），使用缓存中的编译产物"
  else
    source_library="$WORK/out/$id/$library"
  fi
  [[ -f "$source_library" ]] || {
    echo "error: 未生成预期产物: $source_library" >&2
    exit 1
  }
  mkdir -p "$RESOURCES/$id"
  destination="$RESOURCES/$id/libghostty-vt-$id.$ext"
  cp "$source_library" "$destination"
  chmod 755 "$destination"
  echo "    -> $destination"
done

echo "==> 完成。资源目录: $RESOURCES"
( cd "$RESOURCES" && "${sha256_cmd[@]}" */libghostty-vt-* 2>/dev/null ) || true
