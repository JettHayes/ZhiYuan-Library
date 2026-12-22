package com.zhiyuan.library.util;

import com.zhiyuan.library.common.ResultCode;
import com.zhiyuan.library.constant.RoleConstant;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.ServiceException;

/**
 * 鉴权辅助工具类：提供当前登录用户提取与角色权限校验方法。
 */
public final class AuthUtils {
    private AuthUtils() {
    }

    /** 要求当前请求已通过登录认证，否则抛出 401 异常 */
    public static User requireCurrentUser() {
        User user = JwtTokenUtils.getCurrentUser();
        if (user == null) {
            throw new ServiceException(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg());
        }
        return user;
    }

    /** 要求当前用户为系统管理员（ADMIN） */
    public static void requireAdmin(User user) {
        if (user == null) {
            throw new ServiceException(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg());
        }
        if (!RoleConstant.ADMIN.equals(user.getRoleType())) {
            throw new ServiceException(ResultCode.FORBIDDEN.getCode(), ResultCode.FORBIDDEN.getMsg());
        }
    }

    /** 要求当前用户为管理员或图书管理员（ADMIN / LIBRARIAN） */
    public static void requireAdminOrLibrarian(User user) {
        if (user == null) {
            throw new ServiceException(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMsg());
        }
        if (!RoleConstant.ADMIN.equals(user.getRoleType()) && !RoleConstant.LIBRARIAN.equals(user.getRoleType())) {
            throw new ServiceException(ResultCode.FORBIDDEN.getCode(), ResultCode.FORBIDDEN.getMsg());
        }
    }
}
