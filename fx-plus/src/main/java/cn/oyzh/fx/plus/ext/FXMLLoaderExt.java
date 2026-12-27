package cn.oyzh.fx.plus.ext;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ResourceUtil;
import cn.oyzh.fx.plus.controller.ControllerFactory;
import cn.oyzh.i18n.I18nResourceBundle;
import javafx.fxml.FXMLLoader;
import javafx.fxml.JavaFXBuilderFactory;

/**
 * fxml加载器扩展
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class FXMLLoaderExt extends FXMLLoader {

    {
        this.setBuilderFactory(new JavaFXBuilderFactory());
        this.setControllerFactory(new ControllerFactory());
    }

    /**
     * 加载
     *
     * @param fxmlUrl fxml地址
     * @param <T> 泛型类型
     * @return 内容
     */
    public <T> T load(String fxmlUrl) {
        try {
            this.setLocation(ResourceUtil.getResource(fxmlUrl));
            this.setResources(I18nResourceBundle.INSTANCE);
            return super.load();
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("load fxml fail, url:{} err:{}", fxmlUrl, ex.getMessage());
        }
        return null;
    }

    /**
     * 从地址加载
     *
     * @param fxmlUrl 资源地址
     * @return 加载结果
     */
    public static FXMLResult loadFromUrl(String fxmlUrl) {
        FXMLLoaderExt loader = new FXMLLoaderExt();
        return new FXMLResult(loader.load(fxmlUrl), loader.getController());
    }
}
