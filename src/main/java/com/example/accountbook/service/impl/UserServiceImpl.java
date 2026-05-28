package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accountbook.common.BizException;
import com.example.accountbook.dto.ChangePasswordRequest;
import com.example.accountbook.dto.UserLoginRequest;
import com.example.accountbook.dto.UserRegisterRequest;
import com.example.accountbook.entity.User;
import com.example.accountbook.mapper.UserMapper;
import com.example.accountbook.security.JwtUtil;
import com.example.accountbook.service.UserService;
import com.example.accountbook.util.PasswordUtil;
import com.example.accountbook.vo.LoginVO;
import com.example.accountbook.vo.UserVO;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UserVO register(UserRegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encrypt(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setTokenVersion(0);
        userMapper.insert(user);
        return toUserVO(user);
    }

    @Override
    public LoginVO login(UserLoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (user == null || !PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (PasswordUtil.isLegacyHash(user.getPassword())) {
            user.setPassword(PasswordUtil.encrypt(request.getPassword()));
            userMapper.updateById(user);
        }
        if (user.getTokenVersion() == null) {
            user.setTokenVersion(0);
            userMapper.updateById(user);
        }
        JwtUtil.TokenResult tokenResult = jwtUtil.generate(user);
        return new LoginVO(user.getId(), user.getUsername(), user.getNickname(), tokenResult.token(), tokenResult.expireAt());
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = getUserOrThrow(userId);
        return toUserVO(user);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = getUserOrThrow(userId);
        if (!PasswordUtil.matches(request.getOldPassword(), user.getPassword())) {
            throw new BizException("旧密码错误");
        }

        user.setPassword(PasswordUtil.encrypt(request.getNewPassword()));
        user.setTokenVersion(nextTokenVersion(user));
        userMapper.updateById(user);
    }

    @Override
    public void logout(Long userId) {
        User user = getUserOrThrow(userId);
        user.setTokenVersion(nextTokenVersion(user));
        userMapper.updateById(user);
    }

    private User getUserOrThrow(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(401, "用户不存在，请重新登录");
        }
        return user;
    }

    private UserVO toUserVO(User user) {
        return new UserVO(user.getId(), user.getUsername(), user.getNickname());
    }

    private Integer nextTokenVersion(User user) {
        return (user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1;
    }
}
