package scm.erp.car.enums;

import lombok.Getter;

/**
 * 车辆状态枚举（启用/禁用）
 */
@Getter
public enum CarStatusEnum {
    /** 启用 */
    ENABLE(0, "启用"),
    /** 禁用 */
    DISABLE(1, "禁用");

    /** 数据库存储值 */
    private final Integer code;
    /** 前端展示名称 */
    private final String desc;

    CarStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举（用于数据库值转换）
     */
    public static CarStatusEnum getByCode(Integer code) {
        for (CarStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("无效的车辆状态：" + code);
    }
}