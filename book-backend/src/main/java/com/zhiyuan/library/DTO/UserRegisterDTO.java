package com.zhiyuan.library.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求 DTO（不接收客户端传入的角色与状态字段）。
 */
@Data
public class UserRegisterDTO {
    /** 登录用户名（去首尾空格后 3-50 字符） */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 登录密码（6-64 字符，且 UTF-8 编码不超过 72 字节） */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度须在 6 到 64 个字符之间")
    private String password;

    /** 显示名称 / 昵称（可选，最长 50 字符） */
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String name;
}
