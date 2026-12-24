package com.zhiyuan.library.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyuan.library.DTO.UserRegisterDTO;
import com.zhiyuan.library.VO.UserVO;
import com.zhiyuan.library.constant.RoleConstant;
import com.zhiyuan.library.constant.UserStatusConstant;
import com.zhiyuan.library.controller.AuthController;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.GlobalExceptionHandler;
import com.zhiyuan.library.exception.ServiceException;
import com.zhiyuan.library.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户注册单元测试：验证注册成功、角色/状态固定、BCrypt 加密、重名（含并发 DuplicateKeyException）与参数边界校验。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceRegisterTest {

    @Mock
    private UserMapper userMapper;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @InjectMocks
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController();
        ReflectionTestUtils.setField(controller, "authService", authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerShouldFixRoleToUserAndEncodePassword() {
        when(userMapper.selectOne(any())).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User inserted = invocation.getArgument(0);
            inserted.setId(100L);
            return 1;
        });

        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("  alice  ");
        dto.setPassword("secret123");
        dto.setName("  Alice  ");

        UserVO vo = authService.register(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();

        assertEquals("alice", saved.getUsername());
        assertEquals("Alice", saved.getName());
        assertEquals(RoleConstant.USER, saved.getRoleType());
        assertEquals(UserStatusConstant.ENABLED, saved.getStatus());
        assertNotEquals("secret123", saved.getPassword());
        assertTrue(passwordEncoder.matches("secret123", saved.getPassword()));

        assertEquals(100L, vo.getId());
        assertEquals("alice", vo.getUsername());
        assertEquals(RoleConstant.USER, vo.getRoleType());
        assertEquals(UserStatusConstant.ENABLED, vo.getStatus());
        assertNull(vo.getToken());
    }

    @Test
    void registerEndpointShouldIgnoreClientRoleAndStatus() throws Exception {
        when(userMapper.selectOne(any())).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User inserted = invocation.getArgument(0);
            inserted.setId(101L);
            return 1;
        });

        String payload = new ObjectMapper().writeValueAsString(java.util.Map.of(
                "username", "bob_user",
                "password", "pass123456",
                "name", "Bob",
                "roleType", RoleConstant.ADMIN,
                "status", UserStatusConstant.DISABLED
        ));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.username").value("bob_user"))
                .andExpect(jsonPath("$.data.roleType").value(RoleConstant.USER))
                .andExpect(jsonPath("$.data.status").value(UserStatusConstant.ENABLED));
    }

    @Test
    void registerShouldFailWhenUsernameAlreadyExists() {
        User existing = new User();
        existing.setId(1L);
        existing.setUsername("alice");
        when(userMapper.selectOne(any())).thenReturn(existing);

        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("alice");
        dto.setPassword("secret123");

        ServiceException ex = assertThrows(ServiceException.class, () -> authService.register(dto));
        assertEquals("用户名已存在", ex.getMessage());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void registerShouldReturnFriendlyMessageOnConcurrentDuplicateKey() {
        when(userMapper.selectOne(any())).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenThrow(new DuplicateKeyException("Duplicate entry 'alice'"));

        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("alice");
        dto.setPassword("secret123");

        ServiceException ex = assertThrows(ServiceException.class, () -> authService.register(dto));
        assertEquals("用户名已存在", ex.getMessage());
    }

    @Test
    void registerShouldRejectTrimmedShortUsernameAndOver72BytePassword() {
        UserRegisterDTO shortUser = new UserRegisterDTO();
        shortUser.setUsername("  ab  ");
        shortUser.setPassword("secret123");
        ServiceException shortEx = assertThrows(ServiceException.class, () -> authService.register(shortUser));
        assertEquals("400", shortEx.getCode());

        // 25 个中文字符 = 75 字节（UTF-8），字符数在 6-64 内但字节数超过 72
        UserRegisterDTO longUtf8Pwd = new UserRegisterDTO();
        longUtf8Pwd.setUsername("valid_user");
        longUtf8Pwd.setPassword("密".repeat(25));
        ServiceException byteEx = assertThrows(ServiceException.class, () -> authService.register(longUtf8Pwd));
        assertEquals("400", byteEx.getCode());
    }
}
