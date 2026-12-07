package cn.oyzh.fx.db.routine;

import cn.oyzh.fx.db.DBClient;
import cn.oyzh.fx.db.object.DBDatabaseObject;
import cn.oyzh.fx.db.object.DBDialectObject;
import cn.oyzh.fx.db.object.DBNameObject;
import cn.oyzh.fx.db.object.DBSchemaObject;

/**
 * 存储过程对象
 * <p>
 * 仅约束名称契约，供 {@link DBClient} 的例程查询模版统一返回值类型；
 * 各数据库的存储过程模型可自由扩展字段。
 *
 * @author oyzh
 * @since 2026-12-04
 */
public interface DBProcedure extends DBDialectObject, DBNameObject, DBDatabaseObject, DBSchemaObject {
}
