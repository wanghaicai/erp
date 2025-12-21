package scm.erp.dict.domain;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import scm.erp.core.domain.IConvert;

import java.util.Date;
import java.util.Map;

/**
 * 通用模块类型字典（存储所有模块的类型设置）
 */
public class Dict {
    @Data
    public static class Entity implements IConvert {
        private String id;

        // 模块编码（如freight/order/customer）
        @NotBlank(message = "模块编码不能为空")
        @Size(max = 30, message = "模块编码长度不能超过30")
        private String moduleCode;

        // 模块名称（如货运管理/订单管理）
        @NotBlank(message = "模块名称不能为空")
        @Size(max = 50, message = "模块名称长度不能超过50")
        private String moduleName;

        // 类型编码（如AIR/LAND）
        @NotBlank(message = "类型编码不能为空")
        @Size(max = 50, message = "类型编码长度不能超过50")
        private String typeCode;

        // 类型名称（如空运/陆运）
        @NotBlank(message = "类型名称不能为空")
        @Size(max = 50, message = "类型名称长度不能超过50")
        private String typeName;

        // 类型描述
        @Size(max = 200, message = "类型描述长度不能超过200")
        private String typeDesc;

        // 排序号
        private Integer sortNum;

        // 扩展参数（JSON格式，前端自定义）
        private Map<String, Object> extParams;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date createTime;

        private String createUser;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date updateTime;

        private String updateUser;

        private Integer deleteFlag;
    }

    @Data
    public static class Vo extends Entity {
        // VO层复用实体校验规则
    }

    @Data
    public static class SearchVo {
        // 按模块编码查询
        private String moduleCode;
        // 按类型编码/名称模糊查询
        private String typeKey;
        private Integer deleteFlag;
    }
}