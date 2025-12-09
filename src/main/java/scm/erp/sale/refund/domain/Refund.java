package scm.erp.sale.refund.domain;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;
import scm.erp.sale.contract.enums.OrderStatus;
import scm.erp.sale.refund.enums.RefundStatus;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
@Getter
public class Refund {
    @Data
    public static class Entity
            extends CommonFields
            implements IConvert {
        @UUID
        private String id;
        private String refundCode;
        private String orderCode;
        private String planCode;
        private String site;
        private String customerName;
        private Float number;
        private BigDecimal amount = BigDecimal.ZERO;
        private String carNumber;
        private String trailerNumber;
        private String driverName;
        private String phone;
        private String freightName;
        private String freightCode;
        private BigDecimal freightPrice = BigDecimal.ZERO;
        private String remark;
        private Integer orderStatus;
        private Integer refundStatus;

        public String getOrderStatus() {
            if (orderStatus == null) {
                return OrderStatus.DEFAULT.getName();
            }
            return OrderStatus.getByValue(orderStatus);
        }

        public String getRefundStatus() {
            if (refundStatus == null) {
                return RefundStatus.APPLY.getName();
            }
            return RefundStatus.getByValue(refundStatus);
        }
    }
    @Data
    public static class RefundBatchInsertParam {
        // 手动传入的字段
        private String id; // 退款单ID
        private String refundCode; // 退款单号
        private String orderId; // 关联的订单ID（用于查询订单数据）
        private String refundStatus; // 退款状态
        private Date createTime; // 创建时间
        private String createUser; // 创建人
        private Date updateTime; // 更新时间
        private String updateUser; // 更新人
        private String deleteFlag; // 删除标识（0=未删）

    }
    /**
     * 实体继承
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Vo extends Refund.Entity {
    }

    /**
     * 查询
     */
    @Data
    public static class SearchVo {
        private String id;
        private String refundCode;
        private String orderCode;
        private String planCode;
        private String site;
        private String customerName;
        private String carNumber;
        private Integer freightName;
        private OrderStatus orderStatus;
        private RefundStatus refundStatus;
        private Integer deleteFlag;
        // 用于日期范围查询的字段
        private Date createTime;  // 开始时间
        private Date updateTime;    // 结束时间

        // Getter 和 Setter 方法（Lombok 会自动生成，但如果不使用 Lombok，需要手动添加）
        public Date getCreateTime() {
            return createTime;
        }

        public void setCreateTime(Date createTime) {
            this.createTime = createTime;
        }

        public Date getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Date updateTime) {
            this.updateTime = updateTime;
        }
    }

    /**
     * 订单状态批量更新请求参数类
     */
    @Data
    public static class RefundStatusUpdateRequest {

        /**
         * 目标状态（枚举类型，不能为空）
         */
        @NotNull(message = "目标状态不能为空")
        private RefundStatus refundStatus = RefundStatus.APPLY; // 初始化默认值，替代冗余的空值判断

        /**
         * 待更新的订单ID列表（至少1个ID，不能为空）
         */
        @NotEmpty(message = "订单ID列表不能为空")
        private List<String> ids;

        // 移除冗余的getRefundStatus方法，通过Lombok @Data自动生成getter，且字段初始化保证非空
    }
}
