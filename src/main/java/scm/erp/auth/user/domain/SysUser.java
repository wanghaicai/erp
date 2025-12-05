package scm.erp.auth.user.domain;

import lombok.Data;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;
import scm.erp.core.mybatis.interceptor.annotation.UUID;

import java.time.LocalDateTime;

/**
 * 修正：移除嵌套内部类，直接将字段定义在 SysUser 类上
 * 适配 CustomUserDetailsService 中 sysUser.getStatus()/getId() 等调用
 */
@Data // 全局生成 getter/setter，覆盖所有字段
public class SysUser extends CommonFields implements IConvert {
    @UUID
    private String id;          // 注意：原代码是 String 类型（UUID），需同步修改 Mapper 中参数类型（Long → String）
    private String username;
    private String password;
    private String nickname;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}