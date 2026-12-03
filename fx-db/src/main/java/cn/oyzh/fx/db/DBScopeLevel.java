package cn.oyzh.fx.db;

/**
 * 单作用域入参的归属层级
 * <p>
 * 历史调用中，不同数据库只传一个“作用域”参数：MySQL 传的是库名称，Oracle 传的是模式名称。
 * 统一为「库 + 模式」双入参后，仅模式的重载需要据此把单个参数落到正确的层级。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public enum DBScopeLevel {

    /**
     * 单参数表示库名称
     */
    DATABASE {
        @Override
        public String database(String scope) {
            return scope;
        }

        @Override
        public String schema(String scope) {
            return null;
        }
    },

    /**
     * 单参数表示模式名称
     */
    SCHEMA {
        @Override
        public String database(String scope) {
            return null;
        }

        @Override
        public String schema(String scope) {
            return scope;
        }
    },
    ;

    /**
     * 将单作用域参数解析为库名称
     *
     * @param scope 作用域名称
     * @return 库名称
     */
    public abstract String database(String scope);

    /**
     * 将单作用域参数解析为模式名称
     *
     * @param scope 作用域名称
     * @return 模式名称
     */
    public abstract String schema(String scope);
}
