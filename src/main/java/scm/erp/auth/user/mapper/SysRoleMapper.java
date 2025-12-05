package scm.erp.auth.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import scm.erp.auth.user.domain.SysRole;

import java.util.List;

@Mapper
public interface SysRoleMapper {
    // 根据ID查询角色
    SysRole selectById(@Param("id") Long id);

    // 根据角色编码查询角色
    SysRole selectByRoleCode(@Param("roleCode") String roleCode);

    // 条件查询角色列表
    List<SysRole> selectList(@Param("roleName") String roleName, @Param("roleCode") String roleCode);

    // 新增角色
    int insert(SysRole role);

    // 修改角色
    int updateById(SysRole role);

    // 删除角色
    int deleteById(@Param("id") Long id);

    // 批量删除角色
    int deleteBatchIds(@Param("ids") List<Long> ids);

    // 给角色分配权限（批量插入关联）
    int insertRolePermRelations(@Param("roleId") Long roleId, @Param("permIds") List<Long> permIds);

    // 删除角色的所有权限关联
    int deleteRolePermRelationsByRoleId(@Param("roleId") Long roleId);
}