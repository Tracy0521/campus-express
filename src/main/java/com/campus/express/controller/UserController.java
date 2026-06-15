package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.AdminStatsVO;
import com.campus.express.dto.UserProfileVO;
import com.campus.express.service.AuthService;
import com.campus.express.service.UserManageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;
    private final UserManageService userManageService;

    @GetMapping("/search")
    public ApiResponse<UserProfileVO> searchByPhone(@RequestParam String phone) {
        UserProfileVO vo = authService.searchByPhone(phone);
        return ApiResponse.ok(vo);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserProfileVO>> list() {
        return ApiResponse.ok(userManageService.listUsers());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserProfileVO> update(@PathVariable Long id, @RequestBody UserProfileVO vo) {
        return ApiResponse.ok("更新成功", userManageService.updateUser(id, vo));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userManageService.deleteUser(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminStatsVO> stats() {
        return ApiResponse.ok(userManageService.getStats());
    }
}
