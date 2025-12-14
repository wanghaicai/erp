package scm.erp.common.response;

import lombok.Data;

/**
 * 统一返回结果
 */
@Data
public class Result<T> {
    private int code;       // 状态码：200成功，400参数错误，401未登录，403权限不足，500系统异常
    private String msg;     // 提示信息
    private T data;         // 数据

    // 成功（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 成功（有数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 失败
    public static <T> Result<T> fail(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }

    // 快捷失败方法
    public static <T> Result<T> unauthorized(String msg) {
        return fail(401, msg);
    }

    public static <T> Result<T> forbidden(String msg) {
        return fail(403, msg);
    }

    public static <T> Result<T> badRequest(String msg) {
        return fail(400, msg);
    }

    public static <T> Result<T> serverError(String msg) {
        return fail(500, msg);
    }


}