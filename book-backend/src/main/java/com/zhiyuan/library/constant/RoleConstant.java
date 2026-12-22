package com.zhiyuan.library.constant;

/**
 * 角色常量定义：用于前后端角色鉴权与路由访问控制。
 */
public final class RoleConstant {
    /** 系统管理员 */
    public static final String ADMIN = "ADMIN";
    /** 图书管理员 */
    public static final String LIBRARIAN = "LIBRARIAN";
    /** 普通用户 */
    public static final String USER = "USER";

    private RoleConstant() {
    }
}
