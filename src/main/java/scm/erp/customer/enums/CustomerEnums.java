package scm.erp.customer.enums;

import lombok.Getter;

@Getter
public enum CustomerEnums {

    /** 启用 */
    ENABLE(0, "启用"),
    /** 禁用 */
    DISABLE(1, "禁用");

    /** 数据库存储值 */
    private final Integer code;
    /** 前端展示名称 */
    private final String desc;
    CustomerEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    public static CustomerEnums getByCode(Integer code) {
        for (CustomerEnums item : CustomerEnums.values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        throw new IllegalArgumentException("无效状态"+code);
    }
}
