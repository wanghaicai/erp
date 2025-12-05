package scm.erp.auth.user.service;

import scm.erp.auth.user.domain.SysUser;
import scm.erp.auth.user.domain.SysUserAdd;
import scm.erp.common.response.Result;

import java.util.List;

public interface SysUserService {
    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);

    /**
     * 根据用户ID（String UUID）查询角色编码
     */
    List<String> getRoleCodesByUserId(String userId);

    /**
     * 根据用户ID（String UUID）查询权限编码
     */
    List<String> getPermCodesByUserId(String userId);
    //  新增接口方法（Service层定义，Controller层调用）
    void addUser(SysUserAdd add);
}