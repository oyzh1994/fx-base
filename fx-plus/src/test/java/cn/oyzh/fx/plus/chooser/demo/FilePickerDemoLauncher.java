package cn.oyzh.fx.plus.chooser.demo;

import cn.oyzh.fx.plus.chooser.FXChooser;

/**
 * 文件选择器测试台启动器
 * <p>
 * 以本类作为主类启动，可避免 JavaFX 在 classpath 模式下直接以 Application 子类作为主类时的运行时检查问题，
 * 方便在 IDE 中直接右键运行，或通过 maven exec 插件运行。
 *
 * @author oyzh
 * @since 2026-12-05
 */
public class FilePickerDemoLauncher {

    /**
     * 启动测试台
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        FXChooser.enableNewStyle = false;
        FilePickerDemo.main(args);
    }
}
