package cn.oyzh.fx.db.check;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;
import cn.oyzh.fx.db.object.DBTableNameObject;
import cn.oyzh.fx.db.object.DBObjectUtil;
import javafx.beans.property.SimpleStringProperty;

/**
 * 检查约束接口，统一维护名称、模式、表名、约束子语句的当前值、
 * 原始快照及变更状态。
 *
 * <p>九种数据库的检查约束结构完全一致，方言差异仅体现在生成 SQL 时的标识符引用，
 * 因此本接口不再保留抽象方法。</p>
 *
 * @author oyzh
 * @since 2026-09-02
 */
public interface DBCheck extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject, DBTableNameObject {

    /**
     * 获取约束子语句。
     *
     * @return 约束子语句
     */
    default String getClause() {
        return this.getDataString("clause");
    }

    /**
     * 设置约束子语句。
     *
     * @param clause 约束子语句
     */
    default void setClause(String clause) {
        DBObjectUtil.setString(this, "clause", clause);
    }

    /**
     * 获取约束子语句属性。
     *
     * @return 约束子语句属性
     */
    default SimpleStringProperty clauseProperty() {
        return DBObjectUtil.stringProperty(this, "clause");
    }

    /**
     * 获取约束子语句原始值。
     *
     * @return 原始约束子语句
     */
    default String originalClause() {
        return this.getOriginalDataString("clause");
    }

    /**
     * 约束子语句是否变更。
     *
     * @return 变更结果
     */
    default boolean isClauseChanged() {
        return this.checkOriginalData("clause", this.getClause());
    }

    /*
     * 聚合状态和复制
     */

    /**
     * 是否无效。
     *
     * <p>九种数据库均要求检查约束同时具备名称与约束子语句，因此公共实现统一校验两者。</p>
     *
     * @return 结果
     */
    default boolean isInvalid() {
        return StringUtil.isBlank(this.getName()) || StringUtil.isBlank(this.getClause());
    }

    @Override
    default void initStatus() {
        this.setName(this.getName());
        this.setSchema(this.getSchema());
        this.setDbName(this.getDbName());
        this.setClause(this.getClause());
        this.setTableName(this.getTableName());
    }

    /**
     * 将另一检查约束的公共当前值复制到当前约束。
     *
     * @param check 源约束，允许为 {@code null}
     */
    default void copyCheck(DBCheck check) {
        if (check == null) {
            return;
        }
        this.setName(check.getName());
        this.setSchema(check.getSchema());
        this.setDbName(check.getDbName());
        this.setClause(check.getClause());
        this.setTableName(check.getTableName());
    }
}
