package com.zhiyuan.library.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 请求耗时日志拦截器：记录接口请求方法、路径、响应状态与耗时，便于排障。
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    private static final String START_TIME_ATTR = "requestStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object startObj = request.getAttribute(START_TIME_ATTR);
        long costMs = startObj instanceof Long start ? System.currentTimeMillis() - start : -1;
        int status = response.getStatus();

        if (ex != null || status >= 400) {
            log.warn("API 异常响应: {} {} status={} cost={}ms",
                    request.getMethod(), request.getRequestURI(), status, costMs);
        } else if (!"GET".equalsIgnoreCase(request.getMethod()) && !"OPTIONS".equalsIgnoreCase(request.getMethod())) {
            log.info("API 写请求: {} {} status={} cost={}ms",
                    request.getMethod(), request.getRequestURI(), status, costMs);
        }
    }
}
