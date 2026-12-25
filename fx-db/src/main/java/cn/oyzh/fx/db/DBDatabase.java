package cn.oyzh.fx.db;


import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleStringProperty;

/**
 * 数据库接口，统一维护数据库名称的当前值、原始快照与变更状态。
 *
 * <p>字符集、排序规则、所有者、编码、注释等库属性在此提供统一访问入口，
 * 仅部分数据库支持的属性由具体实现的方言客户端能力开关决定是否在界面展示。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBDatabase extends DBNameObject {

    /**
     * 获取字符集
     *
     * @return 字符集
     */
    default String getCharset() {
        return this.getDataString("charset");
    }

    /**
     * 设置字符集
     *
     * @param charset 字符集
     */
    default void setCharset(String charset) {
        DBObjectUtil.setString(this, "charset", charset);
    }

    /**
     * 获取字符集属性
     *
     * @return 字符集属性
     */
    default SimpleStringProperty charsetProperty() {
        return DBObjectUtil.stringProperty(this, "charset");
    }

    /**
     * 获取排序规则
     *
     * @return 排序规则
     */
    default String getCollation() {
        return this.getDataString("collation");
    }

    /**
     * 设置排序规则
     *
     * @param collation 排序规则
     */
    default void setCollation(String collation) {
        DBObjectUtil.setString(this, "collation", collation);
    }

    /**
     * 获取排序规则属性
     *
     * @return 排序规则属性
     */
    default SimpleStringProperty collationProperty() {
        return DBObjectUtil.stringProperty(this, "collation");
    }

    /**
     * 获取所有者
     *
     * @return 所有者
     */
    default String getOwner() {
        return this.getDataString("owner");
    }

    /**
     * 设置所有者
     *
     * @param owner 所有者
     */
    default void setOwner(String owner) {
        DBObjectUtil.setString(this, "owner", owner);
    }

    /**
     * 获取所有者属性
     *
     * @return 所有者属性
     */
    default SimpleStringProperty ownerProperty() {
        return DBObjectUtil.stringProperty(this, "owner");
    }

    /**
     * 获取字符集编码
     *
     * @return 字符集编码
     */
    default String getEncoding() {
        return this.getDataString("encoding");
    }

    /**
     * 设置字符集编码
     *
     * @param encoding 字符集编码
     */
    default void setEncoding(String encoding) {
        DBObjectUtil.setString(this, "encoding", encoding);
    }

    /**
     * 获取字符集编码属性
     *
     * @return 字符集编码属性
     */
    default SimpleStringProperty encodingProperty() {
        return DBObjectUtil.stringProperty(this, "encoding");
    }

    /**
     * 获取注释
     *
     * @return 注释
     */
    default String getComment() {
        return this.getDataString("comment");
    }

    /**
     * 设置注释
     *
     * @param comment 注释
     */
    default void setComment(String comment) {
        DBObjectUtil.setString(this, "comment", comment);
    }

    /**
     * 是否无效
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
    }
}
