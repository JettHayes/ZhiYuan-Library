package com.zhiyuan.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyuan.library.DTO.UserLoginDTO;
import com.zhiyuan.library.VO.UserVO;
import com.zhiyuan.library.constant.UserStatusConstant;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.exception.ServiceException;
import com.zhiyuan.library.mapper.UserMapper;
import com.zhiyuan.library.util.JwtTokenUtils;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 基础认证服务：提供最小登录校验与 JWT 签发骨架，业务扩展请在此基础上演进。
 */
@Service
public class AuthService {
    @Resource
    private UserMapper userMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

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
