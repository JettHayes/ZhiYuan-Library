package com.zhiyuan.library.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyuan.library.config.JwtInterceptor;
import com.zhiyuan.library.constant.RoleConstant;
import com.zhiyuan.library.constant.UserStatusConstant;
import com.zhiyuan.library.controller.AuthController;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.GlobalExceptionHandler;
import com.zhiyuan.library.mapper.UserMapper;
import com.zhiyuan.library.util.JwtTokenUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 认证全流程与拦截器集成单元测试：验证 schema.sql 内置管理员密码哈希、
 * 注册 -> 登录 -> /current -> /logout -> 旧令牌 401，以及 Redis 异常返回业务码 500。
 */
@ExtendWith(MockitoExtension.class)
class AuthFlowAndInterceptorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserMapper userMapper;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @InjectMocks
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController();
        ReflectionTestUtils.setField(controller, "authService", authService);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticUserMapper", userMapper);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticRedis", redisTemplate);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticJwtSecret", "test-secret-for-auth-flow-verification-32bytes");

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .addMappedInterceptors(new String[]{"/auth/current", "/auth/logout"}, new JwtInterceptor())
                .build();
    }

    @AfterEach
    void tearDown() {
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticUserMapper", null);
        ReflectionTestUtils.setField(JwtTokenUtils.class, "staticRedis", null);
    }

    @Test
    void schemaSqlSeedAdminPasswordShouldMatchAdmin123() throws Exception {
        String sql = Files.readString(Path.of("src/main/resources/sql/schema.sql"), StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("VALUES\\s*\\('admin',\\s*'([^']+)',\\s*'[^']*',\\s*'ADMIN',\\s*1\\)").matcher(sql);
        assertTrue(matcher.find(), "schema.sql 应包含内置管理员 admin 的初始化语句");
        String hash = matcher.group(1);
        assertTrue(passwordEncoder.matches("admin123", hash), "内置管理员 BCrypt 哈希应匹配默认密码 admin123");
    }

    @Test
    void fullAuthLifecycleShouldRevokeTokenOnLogout() throws Exception {
        Map<String, User> usersByName = new ConcurrentHashMap<>();
        Map<Long, User> usersById = new ConcurrentHashMap<>();
        Set<String> blacklist = ConcurrentHashMap.newKeySet();

        when(userMapper.selectOne(any())).thenAnswer(inv -> usersByName.get("demo_user"));
        when(userMapper.insert(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(200L);
            usersByName.put(u.getUsername(), u);
            usersById.put(u.getId(), u);
            return 1;
        });
        when(userMapper.selectById(200L)).thenAnswer(inv -> usersById.get(200L));
        when(redisTemplate.hasKey(anyString())).thenAnswer(inv -> blacklist.contains(inv.getArgument(0)));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doAnswer(inv -> {
            blacklist.add(inv.getArgument(0));
            return null;
        }).when(valueOperations).set(anyString(), anyString(), anyLong(), eq(TimeUnit.SECONDS));

        // 1. 注册
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "demo_user",
                                "name", "演示用户",
                                "password", "demo123456"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.roleType").value(RoleConstant.USER))
                .andExpect(jsonPath("$.data.status").value(UserStatusConstant.ENABLED));

        // 2. 登录
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "demo_user",
                                "password", "demo123456"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
        String token = loginJson.path("data").path("token").asText();

        // 3. 访问 /auth/current 校验登录态
        mockMvc.perform(get("/auth/current").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.username").value("demo_user"));

        // 4. 退出登录写入黑名单
        mockMvc.perform(post("/auth/logout").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"));
        assertFalse(blacklist.isEmpty());

        // 5. 退出后旧令牌访问 /auth/current 返回 401
        mockMvc.perform(get("/auth/current").header("token", token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("401"));
    }

    @Test
    void interceptorShouldReturnBusiness500InsteadOf401WhenRedisUnavailable() throws Exception {
        when(redisTemplate.hasKey(anyString())).thenThrow(new RedisConnectionFailureException("Redis unreachable"));

        String token = JwtTokenUtils.genToken("200", "$2a$10$dummyhash");
        mockMvc.perform(get("/auth/current").header("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.msg").value("认证服务暂时不可用"));
    }
}
