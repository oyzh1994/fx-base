package cn.oyzh.fx.plus.test;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import java.io.File;

/**
 * ShowCompositeChooserTest 测试类。
 *
 * @author oyzh
 * @since 2026-12-06
 */
public class ShowCompositeChooserTest {

    static void main() {
        showCompositeChooser();
    }

    // 在 JavaFX 的控制器或方法中
    public static File showCompositeChooser() {
        final File[] selectedFile = new File[1]; // 用于接收结果

        SwingUtilities.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            // 关键设置：允许同时选择文件和文件夹
            chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            chooser.setMultiSelectionEnabled(true); // 根据需要决定是否多选

            int result = chooser.showOpenDialog(null); // 或传入一个 Swing 父组件
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = chooser.getSelectedFile(); // 获取选中的文件或文件夹
            }
        });

        return selectedFile[0];
    }
}
