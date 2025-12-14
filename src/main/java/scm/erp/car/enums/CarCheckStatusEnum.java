package scm.erp.car.enums;

import lombok.Getter;

/**
 * 车辆审核状态枚举
 */
@Getter
public enum CarCheckStatusEnum {
    /** 已审核 */
    CHECKED(0, "已审核"),
    /** 未审核 */
    UNCHECKED(1, "未审核");

    private final Integer code;
    private final String desc;

    CarCheckStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     */
    public static CarCheckStatusEnum getByCode(Integer code) {
        for (CarCheckStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("无效的审核状态：" + code);
    }
}