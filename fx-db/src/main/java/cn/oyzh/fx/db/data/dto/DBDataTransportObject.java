package cn.oyzh.fx.db.data.dto;

/**
 * 数据传输对象，用于表示一个可勾选的数据传输项。
 *
 * @author oyzh
 * @since 2026-09-01
 */
public class DBDataTransportObject {

    /**
     * 函数名称
     */
    private String name;

    /**
     * 是否选中
     */
    private boolean selected = true;

    /**
     * 具体名称（DB2 SPECIFICNAME，用于同名重载精确定位）
     */
    private String specificName;

    /**
     * 获取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 是否选中。
     *
     * @return 选中
     */
    public boolean isSelected() {
        return selected;
    }

    /**
     * 设置选中。
     *
     * @param selected 是否选中
     */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    /**
     * 获取具体名称。
     *
     * @return 具体名称
     */
    public String getSpecificName() {
        return specificName;
    }

    /**
     * 设置具体名称。
     *
     * @param specificName 具体名称
     */
    public void setSpecificName(String specificName) {
        this.specificName = specificName;
    }
}
