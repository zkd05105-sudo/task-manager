package com.taskmanager.controller;

import com.taskmanager.common.Result;
import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.LoginResponse;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.dto.UserVO;
import com.taskmanager.entity.User;
import com.taskmanager.security.JwtTokenProvider;
import com.taskmanager.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * POST /api/auth/login    — 登录
 * POST /api/auth/register — 注册
 * GET  /api/auth/me       — 获取当前用户
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.ok(response);
    }

    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = userService.register(request);
        return Result.ok(response);
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Result.fail(401, "未登录或登录已过期");
        }
        String username = auth.getName();
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.fail(401, "用户不存在");
        }
        UserVO vo = UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
        return Result.ok(vo);
    }

    /** 刷新 Token（无需旧 token，重新认证后签发新 token）*/
    @PostMapping("/refresh")
    public Result<Map<String, String>> refreshToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Result.fail(401, "未登录或登录已过期");
        }
        User user = userService.getByUsername(auth.getName());
        if (user == null) {
            return Result.fail(401, "用户不存在");
        }
        String newToken = jwtTokenProvider.generateToken(user.getUsername(), user.getRole());
        return Result.ok(Map.of("token", newToken));
    }
}

