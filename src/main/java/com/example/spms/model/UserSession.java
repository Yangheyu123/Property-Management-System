package com.example.spms.model;

import java.time.LocalDateTime;
import java.util.Map;

public class UserSession {
    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private String roleCode;
    private String roleName;
    private LocalDateTime loginTime;

    public UserSession(String token, Map<String, Object> user) {
        this.token = token;
        this.userId = ((Number) user.get("id")).longValue();
        this.username = String.valueOf(user.get("username"));
        this.nickname = String.valueOf(user.get("nickname"));
        this.roleCode = String.valueOf(user.get("role_code"));
        this.roleName = String.valueOf(user.get("role_name"));
        this.loginTime = LocalDateTime.now();
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getNickname() {
        return nickname;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }
}
