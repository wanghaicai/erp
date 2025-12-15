package scm.erp.customer.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Transient;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;
import scm.erp.customer.enums.CustomerEnums;
import jakarta.validation.constraints.Size;

import java.util.List;

public class Customer {
    @Data
    public static class Entity extends CommonFields implements IConvert {
        /** 主键ID */
        @UUID
        private String id;

        /** 供应商名称 */

        private String customerName;

        /** 供应商编码 */
        private String customerCode;

        /** 供应商地址 */

        private String customerAddress;

        /** 企业信用代码 */

        private String creditCode;

        /** 联系人 */

        private String contacts;

        /** 联系人职务 */

        private String contactsDuty;

        /** 邮箱 */

        private String email;

        /** 备注 */

        private String remark;

        /** 发票抬头 */

        private String invoiceTitle;

        /** 纳税人识别号 */

        private String number;

        /** 银行账户 */

        private String bankAccount;

        /** 开户银行 */

        private String depositBank;

        /** 供应商电话 */

        private String phone;

        /** 信誉度 */

        private String creditworthiness;

        /** 状态（0-启用，1-禁用） */
        private Integer status;

        /** 货物（逗号分隔） */
        private String fright;

        // ========== 二进制文件字段（替代Blob，MyBatis直接映射） ==========
        /** 图片二进制数据 */
        private byte[] image;
        /** 附件二进制数据 */
        private byte[] accessory;

        // ========== 文件元信息字段 ==========
        /** 图片原始名称 */
        @Size(max = 128, message = "图片名称长度不能超过128字符")
        private String imageFileName;
        /** 图片类型（如image/png） */
        @Size(max = 64, message = "图片类型长度不能超过64字符")
        private String imageFileType;
        /** 图片大小（字节） */
        private Long imageFileSize;
        /** 附件原始名称 */
        @Size(max = 128, message = "附件名称长度不能超过128字符")
        private String accessoryFileName;
        /** 附件类型（如application/pdf） */
        @Size(max = 64, message = "附件类型长度不能超过64字符")
        private String accessoryFileType;
        /** 附件大小（字节） */
        private Long accessoryFileSize;

        // ========== 临时字段（仅接口层接收文件，不入库） ==========
        @Transient
        private MultipartFile imageFile; // 前端上传的图片文件
        @Transient
        private MultipartFile accessoryFile; // 前端上传的附件文件

        // ========== 辅助方法 ==========
        /** 货物列表转字符串 */
        public void setFrightList(List<String> frightList) {
            this.fright = frightList == null ? null : String.join(",", frightList);
        }

        /** 获取状态描述（避免覆盖原status的getter） */
        public String getStatusDesc() {
            if (status == null) {
                return CustomerEnums.ENABLE.getDesc();
            }
            CustomerEnums enums = CustomerEnums.getByCode(status);
            return enums == null ? "" : enums.getDesc();
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Vo extends Entity {
        /** 图片Base64字符串（前端展示用） */
        private String imageBase64;
        /** 附件Base64字符串（前端展示用） */
        private String accessoryBase64;
    }

    @Data
    public static class Search extends CommonFields implements IConvert {
        private String id; // 主键ID
        private String customerName; // 供应商名称（模糊查询）
        private String creditworthiness; // 信誉度
        private Integer status; // 状态
    }
}