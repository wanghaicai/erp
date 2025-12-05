package scm.erp.auth.user.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import scm.erp.auth.user.domain.SysUser;
import scm.erp.auth.user.mapper.UserAuthMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 认证专用UserDetailsService，仅依赖AuthMapper，彻底切断与业务层的依赖
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);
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

        // 4. 加载角色和权限（空值兜底：null→空列表）
        List<String> roleCodes = userAuthMapper.selectRoleCodesByUserId(sysUser.getId());
        List<String> permCodes = userAuthMapper.selectPermCodesByUserId(sysUser.getId());
        if (roleCodes == null) roleCodes = new ArrayList<>();
        if (permCodes == null) permCodes = new ArrayList<>();

        // 5. 拼接权限（过滤空值，避免无效权限）
        List<String> authoritiesList = new ArrayList<>();
        // 角色：加ROLE_前缀，过滤空/空格角色
        for (String role : roleCodes) {
            if (role != null && !role.trim().isEmpty()) {
                authoritiesList.add("ROLE_" + role.trim());
            }
        }
        // 权限：直接添加，过滤空/空格权限
        for (String perm : permCodes) {
            if (perm != null && !perm.trim().isEmpty()) {
                authoritiesList.add(perm.trim());
            }
        }

        // 6. 终极兜底：若权限为空，添加默认权限（避免Spring Security报错）
        if (authoritiesList.isEmpty()) {
            authoritiesList.add("ROLE_DEFAULT"); // 保证权限非空
        }

        // 7. 打印日志（调试用，生产可注释）
        log.info("用户[{}]加载的权限列表：{}", username, authoritiesList);

        // 8. 构建UserDetails（传入非空权限数组）
        return User.withUsername(sysUser.getUsername())
                .password(sysUser.getPassword())
                .authorities(authoritiesList.toArray(new String[0])) // 非空数组
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}