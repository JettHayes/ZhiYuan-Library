package com.zhiyuan.library.common;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.zhiyuan.library.util.JwtTokenUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 脚手架核心工具基础单元测试：验证统一响应封装与 JWT 令牌签发。
 */
class ResultAndJwtTest {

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
}
