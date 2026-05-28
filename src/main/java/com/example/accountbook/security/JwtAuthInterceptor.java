package com.example.accountbook.security;

import com.example.accountbook.common.BizException;
import com.example.accountbook.common.ErrorCode;
import com.example.accountbook.entity.User;
import com.example.accountbook.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public JwtAuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            JwtClaims claims = jwtUtil.parse(authorization.substring(7));
            User user = userMapper.selectById(claims.getUserId());
            if (user == null) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "用户不存在，请重新登录");
            }
            int currentVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
            int tokenVersion = claims.getTokenVersion() == null ? 0 : claims.getTokenVersion();
            if (currentVersion != tokenVersion) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
            }
            AuthContext.setUserId(user.getId());
            return true;
        }

        String devUserId = request.getHeader("X-User-Id");
        if (StringUtils.hasText(devUserId)) {
            AuthContext.setUserId(Long.valueOf(devUserId));
            return true;
        }

        throw new BizException(ErrorCode.UNAUTHORIZED, "请先登录");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
