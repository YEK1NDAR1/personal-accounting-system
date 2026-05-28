package com.example.accountbook.vo;

public class LoginVO {

    private Long userId;
    private String username;
    private String nickname;
    private String token;
    private Long expireAt;

    public LoginVO() {
    }

    public LoginVO(Long userId, String username, String nickname) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
    }

    public LoginVO(Long userId, String username, String nickname, String token, Long expireAt) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.token = token;
        this.expireAt = expireAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(Long expireAt) {
        this.expireAt = expireAt;
    }
}
