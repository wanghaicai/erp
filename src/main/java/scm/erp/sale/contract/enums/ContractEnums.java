package scm.erp.sale.contract.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import scm.erp.core.mybatis.type.EnumValue;

/**
 * 合同相关枚举整合类
 * 包含：配送方式、合同状态、支付方式
 */
@Slf4j
public class ContractEnums {

    /**
     * 配送方式枚举
     */
    @Getter
    public enum DeliveryType {
        CAR(0, "陆路运输"),
        SHIP(1, "海上运输"),
        AIRPLANE(2, "飞机"),
        TRAIN(3, "火车");

        private static final DeliveryType[] VALUES = values();

        @JsonValue
        @EnumValue
        private final Integer value;
        private final String name;

        DeliveryType(Integer value, String name) {
            this.value = value;
            this.name = name;
        }

        /**
         * 根据value获取枚举实例
         * @param value 枚举值
         * @return 匹配的枚举 | null（value为null时）| 抛异常（无匹配值时）
         */
        public static DeliveryType getByValue(Integer value) {
            if (value == null) {
                log.warn("查询配送方式时传入的value为null，返回null");
                return null;
            }
            for (DeliveryType type : VALUES) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            log.warn("未找到匹配的配送方式，value={}", value);
            throw new IllegalArgumentException("未知配送方式值：" + value);
        }
    }

    /**
     * 合同状态枚举
     */
    @Getter
    public enum ContractStatus {
        SIGN(0, "已签订"),
        SIGNING(1, "待签订"),
        EXPIRE(2, "已过期");

        private static final ContractStatus[] VALUES = values();

        @JsonValue
        @EnumValue
        private final Integer value;
        private final String name;

        ContractStatus(Integer value, String name) {
            this.value = value;
            this.name = name;
        }

        /**
         * 根据value获取枚举实例
         * @param value 枚举值
         * @return 匹配的枚举 | SIGN（value为null时）| 抛异常（无匹配值时）
         */
        public static ContractStatus getByValue(Integer value) {
            if (value == null) {
                log.warn("查询合同状态时传入的value为null，返回默认状态[已签订]");
                return SIGN;
            }
            for (ContractStatus status : VALUES) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            log.warn("未找到匹配的合同状态，value={}", value);
            throw new IllegalArgumentException("未知合同状态值：" + value);
        }
    }

    /**
     * 支付方式枚举
     */
    @Getter
    public enum PayType {
        CARD(0, "银行卡"),
        CASH(1, "现金"),
        WECHAT(2, "微信"),
        ALIPAY(3, "支付宝");

        private static final PayType[] VALUES = values();

        @JsonValue
        @EnumValue
        private final Integer value;
        private final String name;

        PayType(Integer value, String name) {
            this.value = value;
            this.name = name;
        }

        /**
         * 根据value获取枚举实例
         * @param value 枚举值
         * @return 匹配的枚举 | null（value为null时）| 抛异常（无匹配值时）
         */
        public static PayType getByValue(Integer value) {
            if (value == null) {
                log.warn("查询支付方式时传入的value为null，返回null");
                return null;
            }
            for (PayType type : VALUES) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            log.warn("未找到匹配的支付方式，value={}", value);
            throw new IllegalArgumentException("未知支付方式值：" + value);
        }
    }

    // 私有化构造方法，防止外部实例化
    private ContractEnums() {}
}