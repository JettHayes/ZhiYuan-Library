package com.zhiyuan.library.common;

/**
 * 统一响应状态码枚举：定义接口返回的标准 code / msg 对。
 */
public enum ResultCode {
    /** 操作成功 */
    SUCCESS("200", "操作成功"),
    /** 通用失败 */
    ERROR("-1", "操作失败，请稍后重试"),
    /** 请求参数校验不通过 */
    VALIDATE_FAILED("400", "参数校验失败"),
    /** 未登录或 token 失效 */
    UNAUTHORIZED("401", "未登录或登录已失效"),
    /** 无权限访问目标资源 */
    FORBIDDEN("403", "没有相关权限"),
    /** 资源不存在 */
    NOT_FOUND("404", "资源不存在"),
    /** 服务器内部异常 */
    SYSTEM_ERROR("500", "系统繁忙，请稍后重试");

    private final String code;
    private final String msg;

    ResultCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
