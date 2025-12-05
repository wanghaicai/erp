package scm.erp.auth.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import scm.erp.auth.user.domain.SysUser;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface SysUserMapper {
    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询角色编码
     */
    List<String> selectRoleCodesByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID查询权限编码
     */
    List<String> selectPermCodesByUserId(@Param("userId") String userId);
    /**
     * 补充：检查用户名是否存在（对应报错的countByUsername）
     */
    int countByUsername(@Param("username") String username);

    /**
     * 补充：新增用户（若之前未定义）
     */
    int insert(SysUser sysUser);

    /**
     * 补充：新增用户-角色关联（若之前未定义）
     */
    int insertUserRoleRelations(
            @Param("userId") String userId,
            @Param("roleIds") List<String> roleIds
    );
}