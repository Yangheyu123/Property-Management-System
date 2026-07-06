package com.example.spms.config;

import com.example.spms.exception.ApiException;
import com.example.spms.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String CURRENT_TOKEN = "CURRENT_TOKEN";

    private final TokenService tokenService;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(401, "请先登录");
        }
        String token = header.substring(7);
        if (tokenService.getSession(token) == null) {
            throw new ApiException(401, "登录状态已失效");
        }
        request.setAttribute(CURRENT_TOKEN, token);
        return true;
    }
}

// [bug-interceptor] fix: 优化拦截器白名单与 token 校验逻辑
