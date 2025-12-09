package scm.erp.sale.order.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import scm.erp.core.mybatis.type.EnumValue;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j // 用于日志输出（若项目引入lombok）
public enum OrderStatus {
    // 枚举常量（保持不变）
    DEFAULT(0, "默认"),
    RECEPTION(1, "签到"),
    ENTRANCE(2, "入场"),
    TARE(3, "称皮"),
    SHIPPING(4, "装货"),
    ROUGH(5, "称毛"),
    LEAVE(6, "出厂"),
    FINISH(7, "完成"),
    CHECK(8, "审核");

    // 静态缓存：枚举数组（在所有常量定义后、构造方法前或后均可，建议放在常量后）
    private static final OrderStatus[] VALUES = values();

    // getter方法（保持不变）
    // 成员变量（保持不变）
    @JsonValue
    @EnumValue
    private final Integer value;
    private final String name;

    // 构造方法（保持不变）
    OrderStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    // 优化后的getByValue方法（放在getter之后，作为工具方法）
    public static String getByValue(Integer value) {
        // 防御空指针：若输入value为null，直接返回默认值或抛异常
        if (value == null) {
            log.warn("查询订单状态时传入的value为null，返回默认状态");
            return DEFAULT.getName();
        }
        // 遍历缓存的枚举数组（避免每次调用values()生成新数组）
        for (OrderStatus status : VALUES) {
            if (status.value.equals(value)) {
                return status.getName();
            }
        }
        // 未找到匹配值时的处理（根据业务需求选择）
        log.warn("未找到匹配的订单状态，value={}，返回默认状态", value);
//        return DEFAULT; // 或抛异常：
        throw new IllegalArgumentException("未知订单状态值：" + value);
    }
}