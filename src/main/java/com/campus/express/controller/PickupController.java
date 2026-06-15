package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.*;
import com.campus.express.security.SecurityUtils;
import com.campus.express.service.PickupService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pickup")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PickupController {

    private final PickupService pickupService;

    @GetMapping("/preview")
    public ApiResponse<PackagePreviewVO> preview(
            @RequestParam(required = false) String pickupCode,
            @RequestParam(required = false) String phone) {
        if (pickupCode != null && !pickupCode.isBlank()) {
            return ApiResponse.ok(pickupService.previewByCode(pickupCode));
        }
        return ApiResponse.ok(pickupService.previewByPhone(phone));
    }

    @PostMapping("/verify")
    public ApiResponse<PackagePreviewVO> verify(@RequestBody PickupVerifyRequest request) {
        PackagePreviewVO result = pickupService.verify(request, SecurityUtils.getCurrentUserId());
        return ApiResponse.ok(result.getMessage(), result);
    }

    @GetMapping("/logs/today")
    public ApiResponse<List<VerificationLogVO>> todayLogs() {
        return ApiResponse.ok(pickupService.todayLogs());
    }

    @GetMapping("/stats/today")
    public ApiResponse<PickupStatsVO> todayStats() {
        return ApiResponse.ok(pickupService.todayStats());
    }
}
