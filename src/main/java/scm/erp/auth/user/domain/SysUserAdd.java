package scm.erp.auth.user.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户新增请求参数
 */
@Data
public class SysUserAdd {
    /**
     * 用户名（必填，唯一，长度2-20）
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20, message = "用户名长度需在2-20之间")
    private String username;

    /**
     * 密码（必填，长度6-20）
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在6-20之间")
    private String password;

    /**
     * 昵称（必填）
     */
    @NotBlank(message = "昵称不能为空")
    private String nickname;

    /**
     * 状态（默认1-启用，0-禁用）
     */
    private Integer status = 1;

    /**
     * 关联角色ID列表（可选，新增时分配角色）
     */
    private List<String> roleIds;
}