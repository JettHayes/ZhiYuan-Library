package com.zhiyuan.library.exception;

import com.zhiyuan.library.common.ResultCode;

/**
 * 自定义业务异常：用于在服务层或校验层主动中断流程并返回可控状态码与中文提示。
 */
public class ServiceException extends RuntimeException {
    private final String code;

    public ServiceException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
    }

    public ServiceException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
