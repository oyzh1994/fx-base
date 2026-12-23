package cn.oyzh.fx.plus.gui.setting;

import cn.oyzh.fx.plus.controls.label.FXLabel;

/**
 * 设置右侧导航栏
 *
 * @author oyzh
 * @since 2024-12-30
 */
public class SettingRightNavBar extends FXLabel {

    {
        this.disableFont();
        this.setFontSize(13);
        this.setHeight(30);
        this.setMaxHeight(30);
        this.setMinHeight(30);
        this.setPrefHeight(30);
        this.setFontWeight2(700);
        this.setId("right-nav-bar");
        this.addClass("accent");
    }
}
