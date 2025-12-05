package scm.erp.auth.user.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import scm.erp.auth.user.domain.SysUserAdd;
import scm.erp.auth.user.service.SysUserService;
import scm.erp.common.response.Result;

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
        sysUserService.addUser(add); // 调用Service层方法
        return Result.success("新增用户成功");
    }
}