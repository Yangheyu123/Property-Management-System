package com.example.spms.controller;

import com.example.spms.common.Result;
import com.example.spms.config.AuthInterceptor;
import com.example.spms.exception.ApiException;
import com.example.spms.model.LoginRequest;
import com.example.spms.model.UserSession;
import com.example.spms.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final JdbcTemplate jdbcTemplate;
    private final TokenService tokenService;

    public AuthController(JdbcTemplate jdbcTemplate, TokenService tokenService) {
        this.jdbcTemplate = jdbcTemplate;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        List<Map<String, Object>> users = jdbcTemplate.queryForList("""
                select u.id, u.username, u.nickname, u.phone, r.role_code, r.role_name
                from sys_user u
                left join sys_role r on r.id = u.role_id and r.is_deleted = 0
                where u.username = ? and u.password = ? and u.enabled = 1 and u.is_deleted = 0
                """, request.getUsername(), request.getPassword());
        if (users.isEmpty()) {
            throw new ApiException(401, "账号或密码错误");
        }
        UserSession session = tokenService.createSession(users.get(0));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", session.getToken());
        data.put("user", session);
        data.put("menus", menusFor(session.getRoleCode()));
        return Result.success(data);
    }

    @GetMapping("/me")
    public Result<UserSession> me(HttpServletRequest request) {
        String token = String.valueOf(request.getAttribute(AuthInterceptor.CURRENT_TOKEN));
        return Result.success(tokenService.getSession(token));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = String.valueOf(request.getAttribute(AuthInterceptor.CURRENT_TOKEN));
        tokenService.remove(token);
        return Result.success();
    }

    private List<Map<String, String>> menusFor(String roleCode) {
        return List.of(
                menu("dashboard", "数据看板", "/dashboard"),
                menu("system", "系统管理", "/system/users"),
                menu("base", "基础数据", "/base/communities"),
                menu("service", "物业服务", "/service/repairs"),
                menu("finance", "财务管理", "/finance/bills")
        );
    }

    private Map<String, String> menu(String code, String name, String path) {
        return Map.of("code", code, "name", name, "path", path);
    }
}
