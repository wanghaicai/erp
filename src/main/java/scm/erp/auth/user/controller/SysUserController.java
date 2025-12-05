package scm.erp.auth.user.controller;

import org.springframework.security.core.GrantedAuthority;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import scm.erp.auth.user.domain.SysUserAdd;
import scm.erp.auth.user.service.SysUserService;
import scm.erp.common.response.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
/**
 * 测试权限接口
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {
    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    /**
     * 仅ADMIN角色可访问
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/list")
    public Result<?> listUser() {
        return Result.success("查询用户列表成功（仅管理员可见）");
    }
    /**
     * 新增用户（仅管理员可操作）
     * ✅ 权限注解、请求注解放在Controller层（正确位置）
     */
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('sys:user:add')")
    @PostMapping("/add")
    public Result<String> addUser(@Valid @RequestBody SysUserAdd add) {
        // 打印当前认证信息
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("当前用户是否认证通过：" + auth.isAuthenticated()); // 必须为 true
        System.out.println("当前用户名：" + auth.getName()); // 应为 admin
        System.out.println("当前权限列表：");
        for (GrantedAuthority authority : auth.getAuthorities()) {
            System.out.println("- " + authority.getAuthority()); // 必须包含 ROLE_ADMIN 和 sys:user:add
        }

        sysUserService.addUser(add);
        return Result.success("新增用户成功");
    }
}