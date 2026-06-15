package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.*;
import com.campus.express.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.ok("账号注册成功，请登录", null);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.ok("欢迎回来，" + response.getName(), response);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.ok("密码重置成功，请登录", null);
    }

    @GetMapping("/sms-code")
    public ApiResponse<String> getSmsCode(@RequestParam String phone) {
        return ApiResponse.ok("验证码已发送（开发环境固定为123456）", "123456");
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileVO> me() {
        return ApiResponse.ok(authService.getProfile(
                com.campus.express.security.SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/profile")
    public ApiResponse<UserProfileVO> updateProfile(@RequestBody UserProfileVO vo) {
        UserProfileVO updated = authService.updateProfile(
                com.campus.express.security.SecurityUtils.getCurrentUserId(), vo);
        return ApiResponse.ok("个人信息已更新", updated);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok("已退出登录", null);
    }
}
