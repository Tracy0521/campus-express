package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.LogisticsDetailVO;
import com.campus.express.dto.LogisticsQueryRequest;
import com.campus.express.security.SecurityUtils;
import com.campus.express.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService logisticsService;

    @GetMapping("/{trackingNumber}")
    public ApiResponse<LogisticsDetailVO> getByTracking(@PathVariable String trackingNumber) {
        LogisticsDetailVO detail = logisticsService.getByTrackingNumber(
                trackingNumber, SecurityUtils.getCurrentUser());
        if ("已签收".equals(detail.getCurrentStatus()) || "已取件".equals(detail.getCurrentStatus())) {
            return ApiResponse.ok("您的包裹已签收", detail);
        }
        return ApiResponse.ok(detail);
    }

    @PostMapping("/query")
    public ApiResponse<LogisticsDetailVO> query(@RequestBody LogisticsQueryRequest request) {
        LogisticsDetailVO detail = logisticsService.query(request, SecurityUtils.getCurrentUser());
        return ApiResponse.ok(detail);
    }

    @GetMapping("/my")
    public ApiResponse<List<LogisticsDetailVO>> myLogistics() {
        return ApiResponse.ok(logisticsService.myLogistics(SecurityUtils.getCurrentUser()));
    }
}
