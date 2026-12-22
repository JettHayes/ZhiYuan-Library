package com.zhiyuan.library.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyuan.library.common.Result;
import com.zhiyuan.library.common.ResultCode;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.util.JwtTokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * JWT 认证拦截器：校验请求头 token 合法性、用户启用状态并将用户对象注入当前请求上下文。
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("token");
        if (token == null || token.isBlank()) {
            writeUnauthorized(response, "未登录或缺少令牌");
            return false;
        }

        User user = JwtTokenUtils.verifyAndLoadUser(token);
        if (user == null) {
            log.warn("JWT 校验失败: method={}, uri={}", request.getMethod(), request.getRequestURI());
            writeUnauthorized(response, "登录已失效，请重新登录");
            return false;
        }

        request.setAttribute(JwtTokenUtils.CURRENT_USER_ATTR, user);
        response.setHeader("Cache-Control", "private, no-store");
        return true;
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("X-Auth-Rejected", "before-handler");
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(
                Result.error(ResultCode.UNAUTHORIZED.getCode(), message)));
    }
}
