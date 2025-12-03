package scm.erp.sale.plan.domain;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.transaction.annotation.Transactional;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.plan.enums.PlanStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.List;


@Data
public class Plan {

    /**
     * 实体
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Entity
            extends CommonFields
            implements IConvert {
        @UUID
        private String id;
        private String planCode;
        private String planType;
        private String customerName;
        private String customerCode;
        private String freightName;
        private String freightCode;
        private String freightPrice;
        private Float salesNumber;
        private BigDecimal salesAmount= BigDecimal.ZERO;
        private String startTime;
        private String endTime;
        private String site;
        private PlanStatus status;


        public PlanStatus getStatus() {
            if (status==null){
                return PlanStatus.DEFAULT;
            }
            return status;
        }
    }

    /**
     * 实体继承
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Vo extends Entity {

    }

    /**
     * 查询
     */
    @Data
    public static class SearchVo {
        private String id;
        private String planCode;
        private String customerName;
        private String freightName;
        private PlanStatus status;
        private Integer deleteFlag;
    }
    @Data
    public static class PlanStatusUpdateRequest {

        /**
         * 目标状态（枚举类型，不能为空）
         */
        @NotNull(message = "目标状态不能为空")
        private PlanStatus palnStatus = PlanStatus.DEFAULT; // 初始化默认值，替代冗余的空值判断

        /**
         * 待更新的订单ID列表（至少1个ID，不能为空）
         */
        @NotEmpty(message = "订单ID列表不能为空")
        private List<String> ids;

        // 移除冗余的getPlanStatus方法，通过Lombok @Data自动生成getter，且字段初始化保证非空
    }
    public static class BatchDeleteRequest {
        // 校验规则：ID列表不能为空，且每个ID必须大于0（根据实际业务调整）
        private List<String> ids;

        // getter/setter 必须有（Spring MVC需要通过setter注入参数）
        public List<String> getIds() {
            return ids;
        }

        public void setIds(List<String> ids) {
            this.ids = ids;
        }
    }

//    @Data
//    public static class ExcelExportVo implements IConvert{
//        @ExcelProperty("品系")
//        private String seriesName;
//        @ExcelProperty("编码")
//        private String seriesCode;
//        @ExcelProperty("创建人")
//        private String createUser;
//        @ExcelProperty("创建时间")
//        private LocalDateTime createTime;
//        @ExcelProperty("状态")
//        private String statusName;
//        @ExcelIgnore
//        private PlanStatus status;
//        @ExcelProperty("备注")
//        private String remark;
//        public String getStatusName(){
//            if (status!=null){
//                return status.getName();
//            }
//            return statusName;
//        }
//    }
//    @Data
//    public static class ExcelVo implements IConvert{
//        @ExcelProperty("父级品系")
//        private String pid;
//        @ExcelProperty("品系名称")
//        private String seriesName;
//        @ExcelProperty("品系编码")
//        private String seriesCode;
//        @ExcelProperty("备注")
//        private String remark;
//    }


}
