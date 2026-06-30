package com.taskmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanager.common.Result;
import com.taskmanager.dto.UserVO;
import com.taskmanager.entity.User;
import com.taskmanager.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户控制器
 * GET /api/users — 用户列表（供任务表单选择负责人）
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    @GetMapping
    public Result<List<UserVO>> listUsers() {
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByAsc(User::getUsername)
        );
        List<UserVO> vos = users.stream().map(u -> UserVO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .realName(u.getRealName())
                .role(u.getRole())
                .build()).collect(Collectors.toList());
        return Result.ok(vos);
    }
}

