package com.zhiyuan.library.common;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.zhiyuan.library.exception.ServiceException;
import com.zhiyuan.library.mapper.UserMapper;
import com.zhiyuan.library.util.JwtTokenUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * 脚手架核心工具基础单元测试：验证统一响应封装、JWT 令牌签发与 Redis 故障处理。
 */
class ResultAndJwtTest {

    @AfterEach
    void resetStaticFields() {
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticUserMapper", null);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticRedis", null);
    }

    @Test
    void resultFactoryShouldProduceExpectedCodes() {
        Result<String> ok = Result.success("ready");
        assertEquals("200", ok.getCode());
        assertEquals("ready", ok.getData());

        Result<Void> err = Result.error(ResultCode.FORBIDDEN.getCode(), "无权限");
        assertEquals("403", err.getCode());
        assertEquals("无权限", err.getMsg());
        assertNull(err.getData());
    }

    @Test
    void jwtTokenShouldContainAudienceAndJti() {
        String token = JwtTokenUtils.genToken("42", "$2a$10$examplehash");
        assertNotNull(token);
        DecodedJWT decoded = JWT.decode(token);
        assertEquals("42", decoded.getAudience().get(0));
        assertNotNull(decoded.getId());
        assertNotNull(decoded.getExpiresAt());
    }

    @Test
    void verifyShouldThrow500WhenRedisFails() {
        UserMapper mockMapper = Mockito.mock(UserMapper.class);
        StringRedisTemplate mockRedis = Mockito.mock(StringRedisTemplate.class);
        when(mockRedis.hasKey(anyString())).thenThrow(new RedisConnectionFailureException("Redis down"));
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticUserMapper", mockMapper);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticRedis", mockRedis);

        String token = JwtTokenUtils.genToken("42", "$2a$10$examplehash");
        ServiceException ex = assertThrows(ServiceException.class, () -> JwtTokenUtils.verifyAndLoadUser(token));
        assertEquals(ResultCode.SYSTEM_ERROR.getCode(), ex.getCode());
        assertEquals("认证服务暂时不可用", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void revokeShouldThrow500WhenRedisWriteFails() {
        StringRedisTemplate mockRedis = Mockito.mock(StringRedisTemplate.class);
        ValueOperations<String, String> mockOps = Mockito.mock(ValueOperations.class);
        when(mockRedis.opsForValue()).thenReturn(mockOps);
        doThrow(new RedisConnectionFailureException("Redis down"))
                .when(mockOps).set(anyString(), anyString(), anyLong(), Mockito.eq(TimeUnit.SECONDS));
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticRedis", mockRedis);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("token", JwtTokenUtils.genToken("42", "$2a$10$examplehash"));

        ServiceException ex = assertThrows(ServiceException.class, () -> JwtTokenUtils.revokeCurrentToken(request));
        assertEquals(ResultCode.SYSTEM_ERROR.getCode(), ex.getCode());
        assertEquals("认证服务暂时不可用", ex.getMessage());
    }
}
