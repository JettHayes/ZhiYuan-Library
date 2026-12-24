package com.zhiyuan.library.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.zhiyuan.library.common.ResultCode;
import com.zhiyuan.library.constant.UserStatusConstant;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.ServiceException;
import com.zhiyuan.library.mapper.UserMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * JWT 令牌工具类：采用服务端主密钥 + 用户密码哈希复合签名（HMAC-SHA256），
 * 支持 2 小时访问令牌签发、验签、当前请求用户提取与 Redis 黑名单吊销。
 */
@Component
public class JwtTokenUtils {
    private static final Logger log = LoggerFactory.getLogger(JwtTokenUtils.class);
    /** 请求上下文中缓存已认证用户对象的属性键 */
    public static final String CURRENT_USER_ATTR = "CURRENT_AUTHENTICATED_USER";
    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    private static UserMapper staticUserMapper;
    private static StringRedisTemplate staticRedis;
    private static volatile String staticJwtSecret;

    @Resource
    private UserMapper userMapper;

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    @Value("${jwt.secret:}")
    private String configuredJwtSecret;

    @PostConstruct
    public void init() {
        staticUserMapper = userMapper;
        staticRedis = stringRedisTemplate;
        if (configuredJwtSecret != null && !configuredJwtSecret.isBlank()) {
            staticJwtSecret = configuredJwtSecret.trim();
        } else {
            staticJwtSecret = generateEphemeralSecret();
            log.warn("未配置 jwt.secret，已生成临时随机签名密钥；生产环境请通过环境变量 JWT_SECRET 固定配置");
        }
    }

    private static String generateEphemeralSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    static String getEffectiveSecret() {
        if (staticJwtSecret == null || staticJwtSecret.isBlank()) {
            synchronized (JwtTokenUtils.class) {
                if (staticJwtSecret == null || staticJwtSecret.isBlank()) {
                    staticJwtSecret = generateEphemeralSecret();
                }
            }
        }
        return staticJwtSecret;
    }

    private static String buildSigningKey(String passwordHash) {
        return getEffectiveSecret() + ":" + (passwordHash == null ? "" : passwordHash);
    }

    /** 签发有效期为 2 小时的 JWT 访问令牌 */
    public static String genToken(String userId, String passwordHash) {
        Instant now = Instant.now();
        return JWT.create()
                .withAudience(userId)
                .withJWTId(UUID.randomUUID().toString())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(2, ChronoUnit.HOURS)))
                .sign(Algorithm.HMAC256(buildSigningKey(passwordHash)));
    }

    /** 校验签名、有效期、黑名单与用户状态并返回已认证用户 */
    public static User verifyAndLoadUser(String token) {
        if (token == null || token.isBlank() || staticUserMapper == null) {
            return null;
        }
        DecodedJWT decoded;
        try {
            decoded = JWT.decode(token);
        } catch (JWTDecodeException e) {
            return null;
        }

        String jti = decoded.getId();
        if (jti != null && staticRedis != null) {
            boolean blacklisted;
            try {
                blacklisted = Boolean.TRUE.equals(staticRedis.hasKey(BLACKLIST_PREFIX + jti));
            } catch (Exception e) {
                log.error("校验 JWT 黑名单失败: jti={}", jti, e);
                throw new ServiceException(ResultCode.SYSTEM_ERROR.getCode(), "认证服务暂时不可用");
            }
            if (blacklisted) {
                return null;
            }
        }

        if (decoded.getAudience() == null || decoded.getAudience().isEmpty()) {
            return null;
        }
        long userId;
        try {
            userId = Long.parseLong(decoded.getAudience().get(0));
        } catch (NumberFormatException e) {
            return null;
        }

        User user = staticUserMapper.selectById(userId);
        if (user == null || !UserStatusConstant.ENABLED.equals(user.getStatus())) {
            return null;
        }

        try {
            JWT.require(Algorithm.HMAC256(buildSigningKey(user.getPassword()))).build().verify(token);
            return user;
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    /** 从当前请求上下文获取已认证用户对象 */
    public static User getCurrentUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        Object cached = request.getAttribute(CURRENT_USER_ATTR);
        if (cached instanceof User user) {
            return user;
        }
        return verifyAndLoadUser(request.getHeader("token"));
    }

    /** 登出时将当前 token 的 jti 写入 Redis 黑名单直至自然过期 */
    public static void revokeCurrentToken(HttpServletRequest request) {
        if (request == null) {
            return;
        }
        String token = request.getHeader("token");
        if (token == null || token.isBlank()) {
            return;
        }
        DecodedJWT decoded;
        try {
            decoded = JWT.decode(token);
        } catch (JWTDecodeException e) {
            return;
        }

        String jti = decoded.getId();
        Date expiresAt = decoded.getExpiresAt();
        if (jti != null && expiresAt != null) {
            long remainMs = expiresAt.getTime() - System.currentTimeMillis();
            if (remainMs > 0) {
                if (staticRedis == null) {
                    log.error("写入 JWT 黑名单失败：Redis 客户端未初始化, jti={}", jti);
                    throw new ServiceException(ResultCode.SYSTEM_ERROR.getCode(), "认证服务暂时不可用");
                }
                long remainSec = (remainMs + 999) / 1000;
                try {
                    staticRedis.opsForValue().set(BLACKLIST_PREFIX + jti, "1", remainSec, TimeUnit.SECONDS);
                } catch (Exception e) {
                    log.error("写入 JWT 黑名单失败: jti={}", jti, e);
                    throw new ServiceException(ResultCode.SYSTEM_ERROR.getCode(), "认证服务暂时不可用");
                }
            }
        }
    }
}
