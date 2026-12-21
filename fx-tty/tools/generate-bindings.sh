#!/usr/bin/env bash
#
# 根据 libghostty-vt 1.1.0 的头文件重新生成 FFM 绑定（jextract 25）。
#
# 用法：
#   GHOSTTY_SRC=/path/to/libghostty-vt-1.1.0 \
#   JEXTRACT=/path/to/jextract-25/bin/jextract \
#   ./fx-tty/tools/generate-bindings.sh
#
# GHOSTTY_SRC 指向官方发布包解压后的目录（含 include/ghostty/vt.h）：
#   https://release.files.ghostty.org/libghostty-vt/1.1.0/libghostty-vt-1.1.0.tar.gz
# JEXTRACT 使用 OpenJDK 官方 jextract 25（25-jextract+2-4）：
#   https://jdk.java.net/jextract/
#
# 注意：1.1.0 的 C API 用 size_t/intptr_t 等固定 64 位类型代替裸 long，
# jextract 25 会推导出 C_LONG_LONG；shared.java 中仍会生成未使用的 C_LONG
# 常量，脚本无条件把它归一化为 64 位，避免换 jextract 版本后在 Windows 上
# 重新引入 32 位布局。
#
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TARGET_PACKAGE="cn.oyzh.fx.tty.ghostty.bindings"
TARGET_DIR="$ROOT/src/main/java/cn/oyzh/fx/tty/ghostty/bindings"

[[ -n "${GHOSTTY_SRC:-}" ]] || { echo "error: 请设置 GHOSTTY_SRC 指向 libghostty-vt 1.1.0 源码目录" >&2; exit 1; }
[[ -f "${JEXTRACT:-}" ]] || { echo "error: 请设置 JEXTRACT 指向 jextract 25 可执行文件" >&2; exit 1; }
"$JEXTRACT" --version >/dev/null || { echo "error: JEXTRACT 不可执行: $JEXTRACT" >&2; exit 1; }

HEADER="$GHOSTTY_SRC/include/ghostty/vt.h"
INCLUDE="$GHOSTTY_SRC/include"
[[ -f "$HEADER" ]] || { echo "error: 找不到 $HEADER" >&2; exit 1; }

TMP="$ROOT/target/jextract-bindings"
mkdir -p "$TMP"
# 用 Python 清理，避免 Windows/Git Bash 下 mktemp 返回盘符路径时 rm -rf 失败
trap 'python3 -c "import shutil,sys; shutil.rmtree(sys.argv[1], ignore_errors=True)" "$TMP"' EXIT

echo "==> jextract: $HEADER"
"$JEXTRACT" \
  -I "$INCLUDE" \
  -t "$TARGET_PACKAGE" \
  --header-class-name ghostty_vt_h \
  --output "$TMP" \
  "$HEADER"

GENERATED="$TMP/cn/oyzh/fx/tty/ghostty/bindings"
[[ -d "$GENERATED" ]] || { echo "error: jextract 未生成预期目录" >&2; exit 1; }

python3 -c "import shutil,sys; shutil.rmtree(sys.argv[1], ignore_errors=True)" "$TARGET_DIR"
mkdir -p "$TARGET_DIR"
cp "$GENERATED"/*.java "$TARGET_DIR/"

SHARED="$TARGET_DIR/ghostty_vt_h\$shared.java"
# jextract 总是生成 C_LONG 常量（即使 1.1.0 没有使用它），其布局随宿主 ABI 变化
# （Windows 上为 32 位）。统一固定为 64 位，保证同一套绑定跨 LP64 / LLP64 可用。
awk '
  /ValueLayout\.Of(Int|Long) C_LONG =/ {
    print "    // jextract derives C_LONG from the host ABI. Ghostty only uses C long for";
    print "    // size_t/intptr_t-like values, which are 64-bit on 64-bit Unix and Windows.";
    print "    // Force a 64-bit layout so the same bindings work on LP64 and LLP64 hosts.";
    print "    public static final ValueLayout.OfLong C_LONG = ValueLayout.JAVA_LONG;";
    next
  }
  { print }
' "$SHARED" > "$SHARED.tmp"
mv "$SHARED.tmp" "$SHARED"
grep -q 'C_LONG = ValueLayout.JAVA_LONG;' "$SHARED" || {
  echo "error: failed to normalize C_LONG layout" >&2
  exit 1
}

if grep -R -n --include='*.java' '\bC_LONG\b' "$TARGET_DIR" \
    | grep -v -E '(// jextract derives C_LONG|ValueLayout.OfLong C_LONG = ValueLayout.JAVA_LONG;)'; then
  echo "error: 生成的绑定仍含未归一化的 C_LONG，跨平台布局可能不一致" >&2
  exit 1
fi

echo "==> 已生成 $(find "$TARGET_DIR" -name '*.java' | wc -l | tr -d ' ') 个绑定文件到 $TARGET_DIR"
echo "    提示：基于 libghostty-vt 1.1.0 头文件，同一套绑定可用于全部 6 个平台。"
