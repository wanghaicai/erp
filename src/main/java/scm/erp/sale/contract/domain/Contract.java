package scm.erp.sale.contract.domain;

import lombok.Data;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Blob;

public class Contract {
    @Data
    public static class Entity
            extends CommonFields
            implements IConvert {
        @UUID
        private String id;
        private String contractCode;  //合同编码
        private String department;  //所属部门
        private String operator;   //经办人
        private String customerCode;  //客户编码
        private String customerName;  //客户名称
        private Data dateSigning;  //签订日期
        private Data deliveryData;  //交货日期
        private Integer deliveryType;   //交货方式
        private Integer payType;    //支付方式
        private Integer status;  //合同状态
        private String taxRate;   //税率
        private String freightName;   //货物名称
        private String freightCode;  //货物编码
        private Float freightNumber;  //货物数量
        private BigDecimal cargoAmount;   //合同金额
        private String remark;  //备注
        private Blob image;   //附件
    }
}
