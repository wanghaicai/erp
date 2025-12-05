package scm.erp.auth.user.domain;

import lombok.Data;
import lombok.Getter;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;

/**
 * 权限实体
 */
@Data
public class SysPermission extends CommonFields implements IConvert {
    @UUID
    private String id;             // 权限ID
    private String permName;     // 权限名
    private String permCode;     // 权限编码（如sys:user:list）
    private String url;          // 接口地址
    private String method;       // 请求方法（GET/POST等）

}