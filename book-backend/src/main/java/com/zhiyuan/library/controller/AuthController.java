package com.zhiyuan.library.controller;

import com.zhiyuan.library.DTO.UserLoginDTO;
import com.zhiyuan.library.DTO.UserRegisterDTO;
import com.zhiyuan.library.VO.UserVO;
import com.zhiyuan.library.common.Result;
import com.zhiyuan.library.entity.User;
import com.zhiyuan.library.service.AuthService;
import com.zhiyuan.library.util.AuthUtils;
import com.zhiyuan.library.util.JwtTokenUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器：提供脚手架注册、登录、当前用户查询与登出吊销接口。
 */
@Tag(name = "基础认证接口")
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Resource
    private AuthService authService;

    /**
     * 普通用户注册接口。
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Valid UserRegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    /**
     * 用户名密码登录接口。
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody @Valid UserLoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    /**
     * 获取当前登录用户的脱敏信息。
     */
    @Operation(summary = "获取当前登录用户")
    @GetMapping("/current")
    public Result<UserVO> current() {
        User currentUser = AuthUtils.requireCurrentUser();
        return Result.success(UserVO.from(currentUser));
    }

    /**
     * 登出并吊销当前访问令牌。
     */
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        JwtTokenUtils.revokeCurrentToken(request);
        return Result.success("退出登录成功", null);
    }
}
