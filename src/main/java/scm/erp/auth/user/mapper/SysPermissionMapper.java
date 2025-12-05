package scm.erp.auth.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import scm.erp.auth.user.domain.SysPermission;

import java.util.List;

@Mapper
public interface SysPermissionMapper {
    // 根据ID查询权限
    SysPermission selectById(@Param("id") Long id);

    // 根据权限编码查询权限
    SysPermission selectByPermCode(@Param("permCode") String permCode);

    // 条件查询权限列表
    List<SysPermission> selectList(@Param("permName") String permName, @Param("permCode") String permCode, @Param("url") String url);

    // 新增权限
    int insert(SysPermission permission);

    // 修改权限
    int updateById(SysPermission permission);

    // 删除权限
    int deleteById(@Param("id") Long id);

    // 批量删除权限
    int deleteBatchIds(@Param("ids") List<Long> ids);

    // 根据角色ID查询权限列表
    List<SysPermission> selectPermsByRoleId(@Param("roleId") Long roleId);

    // 根据用户ID查询权限列表
    List<SysPermission> selectPermsByUserId(@Param("userId") Long userId);
}