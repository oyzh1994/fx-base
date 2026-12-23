package cn.oyzh.fx.plus.gui.text.field;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.fx.plus.gui.skin.ChooseFileTextFieldSkin;
import cn.oyzh.fx.plus.chooser.FileExtensionFilter;
import cn.oyzh.fx.plus.controls.text.field.FXTextField;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * 文件选择框
 *
 * @author oyzh
 * @since 2024-07-04
 */
public class ChooseFileTextField extends FXTextField {

    @Override
    public byte[] getValue() {
        File file = this.skin().getFile();
        if (file != null) {
            return FileUtil.readBytes(file);
        }
        if (super.value() instanceof byte[] bytes) {
            return bytes;
        }
        return null;
    }

    @Override
    public void setValue(Object val) {
        if (val instanceof byte[] bytes) {
            super.setValue(bytes);
        } else if (val instanceof Byte[] bytes) {
            byte[] data = new byte[bytes.length];
            for (int i = 0; i < bytes.length; i++) {
                data[i] = bytes[i];
            }
            super.setValue(data);
        } else if (val instanceof String string) {
            super.setValue(string);
            this.setText(string);
        }
    }

    /**
     * 设置单个文件扩展名过滤器
     *
     * @param filter 文件扩展名过滤器
     */
    public void setFilter(FileExtensionFilter filter) {
        this.setFilters(List.of(filter));
    }

    /**
     * 设置文件扩展名过滤器列表
     *
     * @param filter 文件扩展名过滤器列表
     */
    public void setFilters(List<FileExtensionFilter> filter) {
        this.skin().setFilters(filter);
    }

    /**
     * 是否一直显示图标
     *
     * @return 是否一直显示图标
     */
    public boolean isAlwaysShowGraphic() {
        return this.skin().isAlwaysShowGraphic();
    }

    /**
     * 设置是否一直显示图标
     *
     * @param alwaysShowGraphic 是否一直显示图标
     */
    public void setAlwaysShowGraphic(boolean alwaysShowGraphic) {
        this.skin().setAlwaysShowGraphic(alwaysShowGraphic);
    }

    /**
     * 获取已选文件
     *
     * @return 已选文件
     */
    public File getFile() {
        return this.skin().getFile();
    }

    @Override
    public ChooseFileTextFieldSkin skin() {
        return (ChooseFileTextFieldSkin) super.skin();
    }

    @Override
    protected ChooseFileTextFieldSkin createDefaultSkin() {
        return new ChooseFileTextFieldSkin(this);
    }

    /**
     * 设置文件选中回调
     *
     * @param onSelectedFile 文件选中回调
     */
    public void setOnSelectedFile(Consumer<File> onSelectedFile) {
        this.skin().setOnSelectedFile(onSelectedFile);
    }
}
