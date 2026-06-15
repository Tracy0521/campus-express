package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public ApiResponse<Map<String, String>> home() {
        return ApiResponse.ok("校园快递收发系统后端运行中", Map.of(
                "status", "running",
                "login", "POST /api/auth/login",
                "docs", "见项目 README.md"
        ));
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok(Map.of("status", "UP"));
    }
}
