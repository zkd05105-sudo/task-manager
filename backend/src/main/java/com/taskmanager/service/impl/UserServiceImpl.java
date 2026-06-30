package com.taskmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanager.common.BusinessException;
import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.LoginResponse;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.dto.UserVO;
import com.taskmanager.entity.User;
import com.taskmanager.enums.UserRole;
import com.taskmanager.mapper.UserMapper;
import com.taskmanager.security.JwtTokenProvider;
import com.taskmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查找用户
        User user = getByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成 JWT
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole());

        log.info("用户 {} 登录成功", user.getUsername());
        return new LoginResponse(token, toUserVO(user));
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        // 检查用户名唯一性
        User existingUser = getByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户（注册强制为 INTERN，防止角色伪造提权）
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setRole(UserRole.INTERN.name());

        userMapper.insert(user);

        // 生成 JWT
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole());

        log.info("用户 {} 注册成功，角色: {}", user.getUsername(), user.getRole());
        return new LoginResponse(token, toUserVO(user));
    }

    @Override
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }

    /**
     * 将 User 实体转换为 UserVO
     */
    private UserVO toUserVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

