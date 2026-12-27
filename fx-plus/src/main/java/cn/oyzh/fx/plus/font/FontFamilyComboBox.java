package cn.oyzh.fx.plus.font;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.plus.controls.combo.FXComboBox;
import cn.oyzh.i18n.I18nHelper;

/**
 * 字体名称下拉框
 *
 * @author oyzh
 * @since 2024-04-06
 */
public class FontFamilyComboBox extends FXComboBox<String> {

    {
        this.addItems(FontUtil.getFamilies());
        this.select(null);
        this.setTipText(I18nHelper.fontNameTip());
    }

    /**
     * 获取默认字体名称
     *
     * @return 默认字体名称
     */
    public String getDefault() {
        return FontManager.defaultFont.getFamily();
    }

    @Override
    public void select(String fontFamily) {
        if (StringUtil.isEmpty(fontFamily)) {
            super.select(this.getDefault());
        } else {
            try {
                super.select(fontFamily);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
                super.select(this.getDefault());
            }
        }
    }
}
