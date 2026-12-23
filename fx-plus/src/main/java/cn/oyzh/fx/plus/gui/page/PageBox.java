package cn.oyzh.fx.plus.gui.page;

import cn.oyzh.common.dto.Paging;
import cn.oyzh.fx.plus.gui.svg.glyph.page.PageFirstSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.page.PageLastSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.page.PageNextSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.page.PagePrevSVGGlyph;
import cn.oyzh.fx.plus.gui.svg.glyph.page.PageSettingSVGGlyph;
import cn.oyzh.fx.plus.gui.text.field.NumberTextField;
import cn.oyzh.fx.plus.controls.box.FXHBox;
import cn.oyzh.fx.plus.controls.label.FXLabel;
import cn.oyzh.fx.plus.keyboard.KeyboardUtil;
import cn.oyzh.fx.plus.util.FXUtil;
import cn.oyzh.i18n.I18nManager;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.util.Locale;
import java.util.Objects;

/**
 * 分页面板组件
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class PageBox<T> extends FXHBox {

    /**
     * 是否显示文本组件
     */
    private boolean showText = true;

    /**
     * 文本组件
     */
    private FXLabel text;

    /**
     * 是否显示跳转组件
     */
    private boolean showJump;

    /**
     * 跳页组件
     */
    private NumberTextField jump;

    /**
     * 跳页事件
     */
    private EventHandler<PageEvent.PageJumpEvent> onJumpFired;

    /**
     * 是否显示首页组件
     */
    private boolean showFirst;

    /**
     * 首页
     */
    private PageFirstSVGGlyph firstBtn;

    /**
     * 首页点击事件
     */
    private EventHandler<MouseEvent> onFirstClicked;

    /**
     * 是否显示尾页组件
     */
    private boolean showLast;

    /**
     * 尾页
     */
    private PageLastSVGGlyph lastBtn;

    /**
     * 尾页点击事件
     */
    private EventHandler<MouseEvent> onLastClicked;

    /**
     * 上一页
     */
    private PagePrevSVGGlyph prevBtn;

    /**
     * 上一页点击事件
     */
    private EventHandler<MouseEvent> onPrevClicked;

    /**
     * 下一页
     */
    private PageNextSVGGlyph nextBtn;

    /**
     * 下一页点击事件
     */
    private EventHandler<MouseEvent> onNextClicked;

    /**
     * 是否显示设置组件
     */
    private boolean showSetting;

    /**
     * 设置
     */
    private PageSettingSVGGlyph settingBtn;

    /**
     * 按钮大小
     */
    private String bthSize;

    /**
     * 分页信息
     */
    private Paging<T> paging;

    /**
     * 隐藏控件，如果少于等于1页内容时
     */
    private boolean hideIfLessPage = true;

    /**
     * 设置点击事件
     */
    private EventHandler<MouseEvent> onSettingClicked;

    /**
     * 分页信息文本模板
     */
    private String pageTextTpl = this.pageTextTpl();

    /**
     * 获取解析模板
     *
     * @return 模板内容
     */
    protected String pageTextTpl() {
        if (I18nManager.currentLocale() == Locale.PRC) {
            return "共#count条，每页#limit条，#currentPage/#countPage页";
        }
        if (I18nManager.currentLocale() == Locale.TAIWAN) {
            return "共#count條，每頁#limit條，#currentPage/#countPage頁";
        }
        return "Total #count, Limit #limit, Page #currentPage/#countPage";
    }

    /**
     * 构造分页面板对象。
     */
    public PageBox() {
        this(null);
    }

    /**
     * 构造分页面板对象。
     *
     * @param bthSize 按钮大小
     */
    public PageBox(String bthSize) {
        this.bthSize = bthSize;
        this.init();
    }

    //    private static final Insets DEFAULT_MARGIN = new Insets(3, 0, 0, 5);
    //
    //    private static final Insets DEFAULT_MARGIN1 = new Insets(4, 0, 0, 5);
    //
    //    private static final Insets DEFAULT_MARGIN2 = new Insets(-1.5, 0, 0, 5);

    /**
     * 是否显示文本。
     *
     * @return 显示文本
     */
    public boolean isShowText() {
        return showText;
    }

    /**
     * 是否显示跳转。
     *
     * @return 显示跳转
     */
    public boolean isShowJump() {
        return showJump;
    }

    /**
     * 获取跳转。
     *
     * @return 跳转
     */
    public NumberTextField getJump() {
        return jump;
    }

    /**
     * 设置跳转。
     *
     * @param jump 跳转
     */
    public void setJump(NumberTextField jump) {
        this.jump = jump;
    }

    /**
     * 获取跳转触发。
     *
     * @return 跳转触发
     */
    public EventHandler<PageEvent.PageJumpEvent> getOnJumpFired() {
        return onJumpFired;
    }

    /**
     * 是否显示首页。
     *
     * @return 显示首页
     */
    public boolean isShowFirst() {
        return showFirst;
    }

    /**
     * 获取首页按钮。
     *
     * @return 首页按钮
     */
    public PageFirstSVGGlyph getFirstBtn() {
        return firstBtn;
    }

    /**
     * 设置首页按钮。
     *
     * @param firstBtn 首页按钮
     */
    public void setFirstBtn(PageFirstSVGGlyph firstBtn) {
        this.firstBtn = firstBtn;
    }

    /**
     * 获取首页点击。
     *
     * @return 首页点击
     */
    public EventHandler<MouseEvent> getOnFirstClicked() {
        return onFirstClicked;
    }

    /**
     * 是否显示末页。
     *
     * @return 显示末页
     */
    public boolean isShowLast() {
        return showLast;
    }

    /**
     * 获取末页按钮。
     *
     * @return 末页按钮
     */
    public PageLastSVGGlyph getLastBtn() {
        return lastBtn;
    }

    /**
     * 设置末页按钮。
     *
     * @param lastBtn 末页按钮
     */
    public void setLastBtn(PageLastSVGGlyph lastBtn) {
        this.lastBtn = lastBtn;
    }

    /**
     * 获取末页点击。
     *
     * @return 末页点击
     */
    public EventHandler<MouseEvent> getOnLastClicked() {
        return onLastClicked;
    }

    /**
     * 获取上一页按钮。
     *
     * @return 上一页按钮
     */
    public PagePrevSVGGlyph getPrevBtn() {
        return prevBtn;
    }

    /**
     * 设置上一页按钮。
     *
     * @param prevBtn 上一页按钮
     */
    public void setPrevBtn(PagePrevSVGGlyph prevBtn) {
        this.prevBtn = prevBtn;
    }

    /**
     * 获取上一页点击。
     *
     * @return 上一页点击
     */
    public EventHandler<MouseEvent> getOnPrevClicked() {
        return onPrevClicked;
    }

    /**
     * 设置上一页点击。
     *
     * @param onPrevClicked 上一页点击回调
     */
    public void setOnPrevClicked(EventHandler<MouseEvent> onPrevClicked) {
        this.onPrevClicked = onPrevClicked;
    }

    /**
     * 获取下一页按钮。
     *
     * @return 下一页按钮
     */
    public PageNextSVGGlyph getNextBtn() {
        return nextBtn;
    }

    /**
     * 设置下一页按钮。
     *
     * @param nextBtn 下一页按钮
     */
    public void setNextBtn(PageNextSVGGlyph nextBtn) {
        this.nextBtn = nextBtn;
    }

    /**
     * 获取下一页点击。
     *
     * @return 下一页点击
     */
    public EventHandler<MouseEvent> getOnNextClicked() {
        return onNextClicked;
    }

    /**
     * 设置下一页点击。
     *
     * @param onNextClicked 下一页点击回调
     */
    public void setOnNextClicked(EventHandler<MouseEvent> onNextClicked) {
        this.onNextClicked = onNextClicked;
    }

    /**
     * 是否显示设置。
     *
     * @return 显示设置
     */
    public boolean isShowSetting() {
        return showSetting;
    }

    /**
     * 获取设置按钮。
     *
     * @return 设置按钮
     */
    public PageSettingSVGGlyph getSettingBtn() {
        return settingBtn;
    }

    /**
     * 设置设置按钮。
     *
     * @param settingBtn 设置按钮
     */
    public void setSettingBtn(PageSettingSVGGlyph settingBtn) {
        this.settingBtn = settingBtn;
    }

    /**
     * 获取按钮大小。
     *
     * @return 按钮大小
     */
    public String getBthSize() {
        return bthSize;
    }

    /**
     * 设置按钮大小。
     *
     * @param bthSize 按钮大小
     */
    public void setBthSize(String bthSize) {
        this.bthSize = bthSize;
    }

    /**
     * 获取分页。
     *
     * @return 分页
     */
    public Paging<T> getPaging() {
        return paging;
    }

    /**
     * 是否隐藏如果少于分页。
     *
     * @return 隐藏如果少于分页
     */
    public boolean isHideIfLessPage() {
        return hideIfLessPage;
    }

    /**
     * 获取设置点击。
     *
     * @return 设置点击
     */
    public EventHandler<MouseEvent> getOnSettingClicked() {
        return onSettingClicked;
    }

    /**
     * 获取分页文本模板。
     *
     * @return 分页文本模板
     */
    public String getPageTextTpl() {
        return pageTextTpl;
    }

    /**
     * 设置分页文本模板。
     *
     * @param pageTextTpl 分页文本模板
     */
    public void setPageTextTpl(String pageTextTpl) {
        this.pageTextTpl = pageTextTpl;
    }

    /**
     * 执行初始化
     */
    protected void init() {
        // 首页
        this.firstBtn = new PageFirstSVGGlyph(this.bthSize);
        this.firstBtn.managedBindVisible();
        this.firstBtn.setOnMousePrimaryClicked(e -> {
            this.formatPage();
            if (this.onFirstClicked != null) {
                this.onFirstClicked.handle(e);
            }
        });
        this.firstBtn.setPadding(Insets.EMPTY);

        // 上一页
        this.prevBtn = new PagePrevSVGGlyph(this.bthSize);
        this.prevBtn.setOnMousePrimaryClicked(e -> {
            this.formatPage();
            if (this.onPrevClicked != null) {
                this.onPrevClicked.handle(e);
            }
        });
        this.prevBtn.setPadding(Insets.EMPTY);

        // 下一页
        this.nextBtn = new PageNextSVGGlyph(this.bthSize);
        this.nextBtn.setOnMousePrimaryClicked(e -> {
            this.formatPage();
            if (this.onNextClicked != null) {
                this.onNextClicked.handle(e);
            }
        });
        this.nextBtn.setPadding(Insets.EMPTY);

        // 尾页
        this.lastBtn = new PageLastSVGGlyph(this.bthSize);
        this.lastBtn.managedBindVisible();
        this.lastBtn.setOnMousePrimaryClicked(e -> {
            this.formatPage();
            if (this.onLastClicked != null) {
                this.onLastClicked.handle(e);
            }
        });
        this.lastBtn.setPadding(Insets.EMPTY);

        // 设置
        this.settingBtn = new PageSettingSVGGlyph(this.bthSize);
        this.settingBtn.managedBindVisible();
        this.settingBtn.setOnMousePrimaryClicked(e -> {
            this.formatPage();
            if (this.onSettingClicked != null) {
                this.onSettingClicked.handle(e);
            }
        });
        this.settingBtn.setPadding(Insets.EMPTY);

        // 跳页
        this.jump = new NumberTextField();
        this.jump.setMinVal(1);
        this.jump.setMaxWidth(60);
        this.jump.setFlexHeight("75%");
        this.jump.managedBindVisible();
        this.jump.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (KeyboardUtil.isEnter(event) && this.onJumpFired != null) {
                this.onJumpFired.handle(PageEvent.jump(this.jump.getIntValue() - 1));
                event.consume();
            }
        });
        this.jump.setPadding(Insets.EMPTY);

        // 添加子节点
        this.setChild(this.firstBtn, this.prevBtn, this.jump, this.nextBtn, this.lastBtn, this.settingBtn);

        // 执行初始化
        this.setShowLast(this.showLast);
        this.setShowText(this.showText);
        this.setShowJump(this.showJump);
        this.setShowFirst(this.showFirst);
        this.setShowSetting(this.showSetting);
        this.managedBindVisible();

        Insets insets0 = new Insets(0, 0, 0, 3);
        //        Insets insets1 = new Insets(1, 0, 0, 3);
        // 取代旧的动态 padding 屏障：图标统一按路径包围盒等比适配，不再需要按高度补内边距，
        // 分页控件整体垂直居中即可。
        this.setAlignment(Pos.CENTER_LEFT);
        this.heightProperty().addListener((observable, oldValue, newValue) -> {
            try {
                //                double h1 = (newValue.doubleValue() - this.jump.getRealHeight()) / 2 - 1;
                //                Insets insets1 = new Insets(h1, 0, 0, 0);
                //                this.jump.setPadding(insets1);
                HBox.setMargin(this.jump, insets0);
//                double h2 = (newValue.doubleValue() - this.prevBtn.getRealHeight()) / 2;
//                Insets insets2 = new Insets(h2, 0, 0, 0);
//                this.prevBtn.setPadding(insets2);
//                this.nextBtn.setPadding(insets2);
//                this.lastBtn.setPadding(insets2);
//                this.firstBtn.setPadding(insets2);
//                this.settingBtn.setPadding(insets2);
                HBox.setMargin(this.prevBtn, insets0);
                HBox.setMargin(this.nextBtn, insets0);
                HBox.setMargin(this.lastBtn, insets0);
                HBox.setMargin(this.firstBtn, insets0);
                HBox.setMargin(this.settingBtn, insets0);
                if (this.text != null) {
                    //                    double h3 = (newValue.doubleValue() - this.text.getRealHeight()) / 2 - 1;
                    //                    Insets insets3 = new Insets(h3, 0, 0, 0);
                    //                    this.text.setPadding(insets3);
                    HBox.setMargin(this.text, insets0);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    /**
     * 格式化分页
     */
    private void formatPage() {
        if (this.showText) {
            String text = Objects.requireNonNullElse(this.paging, Paging.EMPTY).formatTpl(this.pageTextTpl);
            FXUtil.runWait(() -> this.text.setText(text));
        }
        if (this.showJump) {
            this.jump.setValue(this.paging.currentPage() + 1);
        }
    }

    /**
     * 刷新
     */
    public void flush() {
        this.formatPage();
    }

    /**
     * 设置分页信息
     *
     * @param paging 分页信息
     */
    public void setPaging(Paging<T> paging) {
        this.paging = paging;
        this.formatPage();
        if (this.hideIfLessPage) {
            this.setVisible(paging.countPage() > 1);
        }
    }

    /**
     * 设置如果少于等于1页内容时，是否隐藏控件
     *
     * @param hideIfLessPage 少于等于1页内容时，是否隐藏控件
     */
    public void setHideIfLessPage(boolean hideIfLessPage) {
        this.hideIfLessPage = hideIfLessPage;
        if (!this.isVisible()) {
            this.setVisible(true);
        }
    }

    /**
     * 设置是否显示文本组件
     *
     * @param showText 是否显示分页信息文本组件
     */
    public void setShowText(boolean showText) {
        this.showText = showText;
        if (showText) {
            if (this.text == null) {
                this.text = new FXLabel();
                this.text.setFlexHeight("70%");
                this.addChild(this.text);
            }
        } else {
            if (this.text != null) {
                this.removeChild(this.text);
                this.text = null;
            }
        }
    }

    /**
     * 设置是否显示首页组件
     *
     * @param showFirst 是否显示首页组件
     */
    public void setShowFirst(boolean showFirst) {
        this.showFirst = showFirst;
        this.firstBtn.setVisible(showFirst);
    }

    /**
     * 设置首行点击事件
     *
     * @param onFirstClicked 首行点击事件
     */
    public void setOnFirstClicked(EventHandler<MouseEvent> onFirstClicked) {
        this.onFirstClicked = onFirstClicked;
        this.setShowFirst(true);
    }

    /**
     * 设置是否显示设置组件
     *
     * @param showSetting 是否显示首页组件
     */
    public void setShowSetting(boolean showSetting) {
        this.showSetting = showSetting;
        this.settingBtn.setVisible(showSetting);
    }

    /**
     * 设置设置点击事件
     *
     * @param onSettingClicked 首行点击事件
     */
    public void setOnSettingClicked(EventHandler<MouseEvent> onSettingClicked) {
        this.onSettingClicked = onSettingClicked;
        this.setShowSetting(true);
    }

    /**
     * 设置是否显示尾页组件
     *
     * @param showLast 是否显示尾页组件
     */
    public void setShowLast(boolean showLast) {
        this.showLast = showLast;
        this.lastBtn.setVisible(showLast);
    }

    /**
     * 设置尾行点击事件
     *
     * @param onLastClicked 尾行点击事件
     */
    public void setOnLastClicked(EventHandler<MouseEvent> onLastClicked) {
        this.onLastClicked = onLastClicked;
        this.setShowLast(true);
    }

    /**
     * 设置是否显示跳页组件
     *
     * @param showJump 是否显示跳页组件
     */
    public void setShowJump(boolean showJump) {
        this.showJump = showJump;
        this.jump.setVisible(showJump);
    }

    /**
     * 设置跳页触发事件
     *
     * @param onJumpFired 跳页触发事件
     */
    public void setOnJumpFired(EventHandler<PageEvent.PageJumpEvent> onJumpFired) {
        this.onJumpFired = onJumpFired;
        this.setShowJump(true);
    }
}
