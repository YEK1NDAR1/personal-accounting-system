package com.example.accountbook.service;

import com.example.accountbook.dto.ChangePasswordRequest;
import com.example.accountbook.dto.UserLoginRequest;
import com.example.accountbook.dto.UserRegisterRequest;
import com.example.accountbook.vo.LoginVO;
import com.example.accountbook.vo.UserVO;

public interface UserService {

    UserVO register(UserRegisterRequest request);

    LoginVO login(UserLoginRequest request);

    UserVO getCurrentUser(Long userId);

    void changePassword(Long userId, ChangePasswordRequest request);

    void logout(Long userId);
}
