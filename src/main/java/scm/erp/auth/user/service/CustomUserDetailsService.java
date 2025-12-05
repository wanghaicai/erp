package scm.erp.auth.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import scm.erp.auth.user.domain.SysUser;
import scm.erp.auth.user.mapper.UserAuthMapper;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证专用UserDetailsService，仅依赖AuthMapper，彻底切断与业务层的依赖
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    // 仅依赖认证专用Mapper，不依赖SysUserService
    private final UserAuthMapper userAuthMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 空值校验
        if (username == null || username.trim().isEmpty()) {
            throw new UsernameNotFoundException("用户名不能为空");
        }

        // 2. 直接从Mapper查询用户（跳过SysUserService）
        SysUser sysUser = userAuthMapper.selectUserByUsername(username.trim());
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在：" + username);
        }

        // 3. 状态校验
        if (sysUser.getStatus() == null || sysUser.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已禁用：" + username);
        }

        // 4. 加载角色和权限（直接从Mapper查询）
        List<String> roleCodes = userAuthMapper.selectRoleCodesByUserId(sysUser.getId());
        List<String> permCodes = userAuthMapper.selectPermCodesByUserId(sysUser.getId());

        // 5. 拼接权限
        String roleAuthorities = roleCodes == null ? "" : roleCodes.stream()
                .map(role -> "ROLE_" + role.trim())
                .collect(Collectors.joining(","));
        String permAuthorities = permCodes == null ? "" : permCodes.stream()
                .map(String::trim)
                .collect(Collectors.joining(","));

        String authorities = roleAuthorities + (permAuthorities.isEmpty() ? "" : "," + permAuthorities);

        // 6. 构建UserDetails
        return User.withUsername(sysUser.getUsername())
                .password(sysUser.getPassword())
                .authorities(authorities.split(","))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}