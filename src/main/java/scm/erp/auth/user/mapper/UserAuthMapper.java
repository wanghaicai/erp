package scm.erp.auth.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import scm.erp.auth.user.domain.SysUser;

import java.util.List;

/**
 * 纯认证专用Mapper，不经过Service层，避免循环依赖
 */
@Mapper
public interface UserAuthMapper {
    /**
     * 根据用户名查询用户（仅认证用）
     */
    SysUser selectUserByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询角色编码
     */
    List<String> selectRoleCodesByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID查询权限编码
     */
    List<String> selectPermCodesByUserId(@Param("userId") String userId);
}