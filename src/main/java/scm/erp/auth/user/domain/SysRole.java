package scm.erp.auth.user.domain;

import lombok.Data;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;

/**
 * 角色实体
 */
@Data
public class SysRole extends CommonFields implements IConvert {
    @UUID
    private String id;             // 角色ID
    private String roleName;     // 角色名
    private String roleCode;     // 角色编码（如ADMIN、USER）
    private String description;  // 描述
}