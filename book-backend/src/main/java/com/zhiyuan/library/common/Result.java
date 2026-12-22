package com.zhiyuan.library.common;

import lombok.Data;

/**
 * 统一 API 响应封装：所有接口返回值均使用此类包装。
 * 包含状态码（code）、提示信息（msg）和业务数据（data）三个字段。
 */
@Data
public class Result<T> {
    /** 业务状态码，参见 {@link ResultCode} */
    private String code;
    /** 提示信息 */
    private String msg;
    /** 响应业务数据，可为 null */
    private T data;

    public Result() {
    }

    public Result(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Result(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 无数据的成功响应 */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg());
    }

    /** 携带数据的成功响应 */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /** 自定义提示信息 + 数据的成功响应 */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /** 默认错误响应 */
    public static <T> Result<T> error() {
        return new Result<>(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMsg());
    }

    /** 自定义错误提示 */
    public static <T> Result<T> error(String msg) {
        return new Result<>(ResultCode.ERROR.getCode(), msg);
    }

    /** 自定义状态码与错误提示 */
    public static <T> Result<T> error(String code, String msg) {
        return new Result<>(code, msg);
    }
}
