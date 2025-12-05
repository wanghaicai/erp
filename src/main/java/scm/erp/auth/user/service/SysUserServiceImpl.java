package scm.erp.auth.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scm.erp.auth.user.domain.SysUser;
import scm.erp.auth.user.domain.SysUserAdd;
import scm.erp.auth.user.mapper.SysUserMapper;
import scm.erp.common.exception.BusinessException;

import java.util.List;

/**
 * 用户服务实现（修正所有错误）
 */
@Service
@RequiredArgsConstructor // 仅注入Mapper和密码加密器，无自注入
public class SysUserServiceImpl implements SysUserService {
    // ✅ 仅注入必要依赖：Mapper + 密码加密器（新增用户需加密密码）
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder; // 需在SecurityConfig中配置该Bean

    // ❌ 删除自注入代码（核心：解决循环依赖）
    // private final SysUserService sysUserService;

    @Override
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public List<String> getRoleCodesByUserId(String userId) {
        return sysUserMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> getPermCodesByUserId(String userId) {
        return sysUserMapper.selectPermCodesByUserId(userId);
    }

    /**
     * 新增用户核心逻辑（Service层纯业务逻辑，无Controller注解）
     */
    @Transactional(rollbackFor = Exception.class) // 事务控制：新增+角色关联原子性
    @Override // 实现SysUserService接口的addUser方法
    public void addUser(SysUserAdd add) {
        // 1. 校验用户名是否重复
        int count = sysUserMapper.countByUsername(add.getUsername());
        if (count > 0) {
            throw new BusinessException("用户名已存在：" + add.getUsername());
        }

        // 2. 构建用户对象，密码加密
        SysUser sysUser = new SysUser();
        sysUser.setUsername(add.getUsername());
        sysUser.setPassword(passwordEncoder.encode(add.getPassword())); // 密码加密
        sysUser.setNickname(add.getNickname());
        sysUser.setStatus(add.getStatus() == null ? 1 : add.getStatus()); // 默认启用

        // 3. 插入用户
        int insertCount = sysUserMapper.insert(sysUser);
        if (insertCount <= 0) {
            throw new BusinessException("新增用户失败");
        }

        // 4. 可选：分配角色（若SysUserAdd包含roleIds）
        if (add.getRoleIds() != null && !add.getRoleIds().isEmpty()) {
            sysUserMapper.insertUserRoleRelations(sysUser.getId(), add.getRoleIds());
        }
    }
}