package scm.erp.sale.plan.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import scm.erp.core.mybatis.type.EnumValue;

@Slf4j
@Getter
public enum PlanStatus {
    DEFAULT(0, "默认"),
    APPLY(1, "提交"),
    REVIEW(2, "审核中"),
    AGREE(3,"已审核"),
    REFUSE(4,"拒绝")
    ;

    private static final PlanStatus[] VALUES = values();

    // getter方法（保持不变）
    // 成员变量（保持不变）
    @JsonValue
    @EnumValue
    private final Integer value;
    private final String name;

    // 构造方法（保持不变）
    PlanStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    // 优化后的getByValue方法（放在getter之后，作为工具方法）
    public static PlanStatus getByValue(Integer value) {
        // 防御空指针：若输入value为null，直接返回默认值或抛异常
        if (value == null) {
            log.warn("查询订单状态时传入的value为null，返回默认状态");
            return DEFAULT;
        }
        // 遍历缓存的枚举数组（避免每次调用values()生成新数组）
        for (PlanStatus status : VALUES) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        // 未找到匹配值时的处理（根据业务需求选择）
        log.warn("未找到匹配的订单状态，value={}，返回默认状态", value);
//        return DEFAULT; // 或抛异常：
        throw new IllegalArgumentException("未知订单状态值：" + value);
    }
}

