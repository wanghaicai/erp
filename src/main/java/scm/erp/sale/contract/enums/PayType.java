package scm.erp.sale.contract.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.extern.slf4j.Slf4j;
import scm.erp.core.mybatis.type.EnumValue;

@Slf4j
public enum PayType {
    CARD(0,"银行卡"),
    CASH(1,"现金"),
    WECHAT(2,"微信"),
    ALIPAY(3,"支付宝");
    private static final PayType[] values = PayType.values();
    @JsonValue
    @EnumValue
    private final Integer value;
    private final String name;
    PayType(Integer value, String name) {
        this.value = value;
        this.name = name;
    }
    public static PayType getByValue(Integer value) {
        if (value == null) {
            log.warn("查询状态时传入的value为null，返回默认状态");
            return null;
        }
        for (PayType payType : values) {
            if (payType.value.equals(value)) {
                return payType;
            }
        }
        log.warn("未找到匹配的状态，value={}，返回默认状态", value);
        throw new IllegalArgumentException("未知状态值：" + value);
    }
}
