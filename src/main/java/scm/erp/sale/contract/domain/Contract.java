package scm.erp.sale.contract.domain;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Transient;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;
import scm.erp.sale.contract.enums.ContractEnums;
import scm.erp.sale.refund.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * 合同实体类
 */
public class Contract {

    /**
     * 合同数据实体（数据库映射）
     */
    @Data  // Lombok 自动生成 getter/setter/toString 等，避免手动编写
    public static class Entity extends CommonFields implements IConvert {
        /**
         * 主键ID（UUID自动生成）
         */
        @UUID
        private String id;

        /**
         * 合同编码
         */
        private String contractCode;

        /**
         * 所属部门
         */
        private String department;

        /**
         * 经办人
         */
        private String operator;

        /**
         * 客户编码
         */
        private String customerCode;

        /**
         * 客户名称
         */
        private String customerName;

        /**
         * 签订日期
         */
        private LocalDate dateSigning;

        /**
         * 交货日期
         */
        private LocalDate deliveryDate;
        /**
         * 结束时间
         */
        private LocalDate endDate;
        /**
         * 交货方式（枚举值：0-陆路运输 1-海上运输 2-飞机 3-火车）
         */
        private Integer deliveryType;

        /**
         * 支付方式（枚举值：0-银行卡 1-现金 2-微信 3-支付宝）
         */
        private Integer payType;

        /**
         * 合同状态（枚举值：0-已签订 1-待签订 2-已过期）
         */
        private Integer contractStatus;

        /**
         * 税率
         */
        private BigDecimal taxRate;

        /**
         * 货物名称
         */
        private String freightName;

        /**
         * 货物编码
         */
        private String freightCode;

        /**
         * 货物数量
         */
        private BigDecimal freightNumber;

        /**
         * 合同金额
         */
        private BigDecimal cargoAmount;
        /**
         * 开始时间
         */
        private LocalDate startTime;
        /**
         * 结束时间
         */
        private LocalDate endTime;
        /**
         * 备注
         */
        private String remark;

        /**
         * 附件
         */

        // ========== 附件相关字段 ==========
        private byte[] image;          // 附件二进制数据（存储到BLOB）
        private String fileName;       // 附件原始名称（如"合同附件.pdf"）
        private String fileType;       // 附件类型（如"application/pdf"）
        private Long fileSize;         // 附件大小（字节）

        // 临时字段：接收前端上传的文件（仅接口层使用，不入库）
        @Transient  // 标记为非持久化字段
        private MultipartFile file;    // Spring文件上传对象

        /**
         * 获取合同状态名称
         */
        public String getContractStatusName() {
            if (contractStatus == null) {
                // 与枚举默认逻辑对齐：ContractStatus.getByValue(null) 返回 SIGN（已签订）
                return ContractEnums.ContractStatus.SIGN.getName();
            }
            try {
                return ContractEnums.ContractStatus.getByValue(contractStatus).getName();
            } catch (IllegalArgumentException e) {
                // 异常兜底：避免无匹配值时崩溃
                return "未知状态";
            }
        }

        /**
         * 获取支付方式名称
         */
        public String getPayTypeName() {
            if (payType == null) {
                return null;
            }
            try {
                return ContractEnums.PayType.getByValue(payType).getName();
            } catch (IllegalArgumentException e) {
                return "未知支付方式";
            }
        }

        /**
         * 获取交货方式名称
         */
        public String getDeliveryTypeName() {
            if (deliveryType == null) {
                return null;
            }
            try {
                return ContractEnums.DeliveryType.getByValue(deliveryType).getName();
            } catch (IllegalArgumentException e) {
                return "未知交货方式";
            }
        }
    }

    /**
     * 实体继承
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Vo extends Contract.Entity {
    }

    /**
     * 查询
     */
    @Data
    public static class SearchVo {
        private String id;
        private String contractCode;
        private String customerName;
        private String customerCode;
        private String freightName;
        private String operator;
        private Date startTime;  // 开始时间
        private Date endTime;   // 结束时间

        public Date getStartTime() {
            return startTime;
        }

        public void setStartTime(Date startTime) {
            this.startTime = startTime;
        }

        public Date getEndTime() {
            return endTime;
        }

        public void setEndDate(Date endTime) {
            this.endTime = endTime;
        }
    }

    /**
     * 合同批量更新状态入参
     */
    @Data
    public class ContractBatchUpdateStatusParam {
        /**
         * 待更新的合同ID列表（必填）
         */
        @NotEmpty(message = "合同ID列表不能为空")
        private List<String> ids;

        /**
         * 合同状态（可选：null则不更新）
         */
        private Integer contractStatus;

        /**
         * 支付方式（可选：null则不更新）
         */
        private Integer payType;

        /**
         * 交货方式（可选：null则不更新）
         */
        private Integer deliveryType;

        /**
         * 操作人ID（必填：用于更新人记录&权限校验）
         */
        @NotNull(message = "操作人ID不能为空")
        private String updateUser;
    }
}