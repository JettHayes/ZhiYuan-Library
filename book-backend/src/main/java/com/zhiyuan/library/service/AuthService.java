package com.zhiyuan.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyuan.library.DTO.UserLoginDTO;
import com.zhiyuan.library.DTO.UserRegisterDTO;
import com.zhiyuan.library.VO.UserVO;
import com.zhiyuan.library.common.ResultCode;
import com.zhiyuan.library.constant.RoleConstant;
import com.zhiyuan.library.constant.UserStatusConstant;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.ServiceException;
import com.zhiyuan.library.mapper.UserMapper;
import com.zhiyuan.library.util.JwtTokenUtils;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * 基础认证服务：提供注册、登录校验与 JWT 签发骨架，业务扩展请在此基础上演进。
 */
@Service
public class AuthService {
    private static final int BCRYPT_MAX_BYTES = 72;

    @Resource
    private UserMapper userMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 注册普通用户：角色固定为 USER、状态固定为启用，密码使用 BCrypt 加密存储。
     */
    public UserVO register(UserRegisterDTO dto) {
        if (dto == null) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "注册参数不能为空");
        }

        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        if (username.length() < 3 || username.length() > 50) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "用户名长度须在 3 到 50 个字符之间");
        }

        String password = dto.getPassword();
        if (password == null || password.isBlank()) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "密码不能为空");
        }
        if (password.length() < 6 || password.length() > 64) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "密码长度须在 6 到 64 个字符之间");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "密码 UTF-8 编码长度不能超过 72 字节");
        }

        String nickname = dto.getName() == null ? null : dto.getName().trim();
        if (nickname != null && nickname.isEmpty()) {
            nickname = null;
        }
        if (nickname != null && nickname.length() > 50) {
            throw new ServiceException(ResultCode.VALIDATE_FAILED.getCode(), "昵称长度不能超过 50 个字符");
        }

        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (existing != null) {
            throw new ServiceException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(nickname);
        user.setRoleType(RoleConstant.USER);
        user.setStatus(UserStatusConstant.ENABLED);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("用户名已存在");
        }

        return UserVO.from(user);
    }

    /**
     * 校验用户名、账号状态与 BCrypt 密码，通过后签发 JWT 并返回脱敏用户信息。
     */
    public UserVO login(UserLoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new ServiceException("用户名或密码错误");
        }
        if (!UserStatusConstant.ENABLED.equals(user.getStatus())) {
            throw new ServiceException("账号已被禁用，请联系管理员");
        }

        UserVO vo = UserVO.from(user);
        vo.setToken(JwtTokenUtils.genToken(String.valueOf(user.getId()), user.getPassword()));
        return vo;
    }
}
