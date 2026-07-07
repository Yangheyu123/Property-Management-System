package com.example.spms.controller;

import com.example.spms.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Result<Map<String, Object>> home() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "智慧物业管理系统后端服务");
        data.put("apiBase", "http://localhost:8080/api/v1");
        data.put("frontend", "http://localhost:5173");
        data.put("loginApi", "POST /api/v1/auth/login");
        data.put("defaultAccount", "admin / admin123");
        data.put("h2Console", "http://localhost:8080/h2-console");
        return Result.success(data);
    }
}

// [refactor-home] refactor: 重构首页接口统一异常处理
