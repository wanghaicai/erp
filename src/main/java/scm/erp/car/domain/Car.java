package scm.erp.car.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import lombok.EqualsAndHashCode;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;


public class Car {
    @Data
    public static class Entity
            extends CommonFields
            implements IConvert {
        @UUID
        private String id; //id
        private String carNumber;  //车牌号
        private String trailerNumber;  //挂牌号
        private String driverName; //司机姓名
        private String phone;  //联系电话
        private String idCard; //身份证号
        private Integer status;  //司机状态
        private Integer checkStatus; //审核状态
    }
    /**
     * 实体继承
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Vo extends Car.Entity {
    }
    @Data
    public static class SearchVo
            extends CommonFields
            implements IConvert {
        private String carNumber;
        private String trailerNumber;
        private String driverName;
        private Integer status;
    }
    /**
     * Excel导入数据接收类（与Excel列对应）
     */
    @lombok.Data
    public static class CarImportData {
        /**
         * Excel列名：车牌号
         */
        private String carNumber;
        /**
         * Excel列名：挂牌号
         */
        private String trailerNumber;
        /**
         * Excel列名：司机姓名
         */
        private String driverName;
        /**
         * Excel列名：联系电话
         */
        private String phone;
        /**
         * Excel列名：身份证号
         */
        private String idCard;
    }
    /**
     * 车辆导入模板实体类（定义Excel表头）
     */
    @Data
    public static class CarImportTemplate {

        /**
         * 车牌号（必填）
         */
        @ExcelProperty(value = "车牌号", index = 0) // index：列顺序
        @ColumnWidth(20) // 列宽
        private String carNumber;

        /**
         * 挂牌号（选填）
         */
        @ExcelProperty(value = "挂牌号", index = 1)
        @ColumnWidth(20)
        private String trailerNumber;

        /**
         * 司机姓名（必填）
         */
        @ExcelProperty(value = "司机姓名", index = 2)
        @ColumnWidth(15)
        private String driverName;

        /**
         * 联系电话（必填）
         */
        @ExcelProperty(value = "联系电话", index = 3)
        @ColumnWidth(20)
        private String phone;

        /**
         * 身份证号（必填）
         */
        @ExcelProperty(value = "身份证号", index = 4)
        @ColumnWidth(30)
        private String idCard;
    }
}
