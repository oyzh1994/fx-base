package cn.oyzh.fx.db;

/**
 *
 * @author oyzh
 * @since 2026-12-03
 */
public interface DBScope {

    DBScope EMPTY = new DBScope() {

        @Override
        public String getSchema() {
            return "";
        }

        @Override
        public void setSchema(String schema) {

        }

        @Override
        public String getDbName() {
            return "";
        }

        @Override
        public void setDbName(String dbName) {

        }
    };

    /**
     * 获取模式名称。
     *
     * @return 模式名称
     */
    String getSchema();

    /**
     * 设置模式名称。
     *
     * @param schema 模式名称
     */
    void setSchema(String schema);

    /**
     * 获取数据库名称。
     *
     * @return 数据库名称
     */
    String getDbName();

    /**
     * 设置数据库名称。
     *
     * @param dbName 数据库名称
     */
    void setDbName(String dbName);
}
