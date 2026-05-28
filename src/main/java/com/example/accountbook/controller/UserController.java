package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.dto.ChangePasswordRequest;
import com.example.accountbook.dto.UserLoginRequest;
import com.example.accountbook.dto.UserRegisterRequest;
import com.example.accountbook.service.UserService;
import com.example.accountbook.security.AuthContext;
import com.example.accountbook.vo.LoginVO;
import com.example.accountbook.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody UserRegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginRequest request) {
        return Result.success(userService.login(request));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(userService.getCurrentUser(AuthContext.getUserId()));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(AuthContext.getUserId(), request);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout(AuthContext.getUserId());
        return Result.success();
    }
}
