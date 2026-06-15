package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.*;
import com.campus.express.service.InboundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/inbound")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InboundController {

    private final InboundService inboundService;

    @PostMapping
    public ApiResponse<InboundResultVO> register(@Valid @RequestBody InboundRequest request) {
        InboundResultVO result = inboundService.register(request);
        return ApiResponse.ok(result.getMessage(), result);
    }

    @PostMapping("/batch")
    public ApiResponse<BatchImportResultVO> batch(@RequestBody List<InboundRequest> requests) {
        BatchImportResultVO result = inboundService.batchRegister(requests);
        return ApiResponse.ok(result.getMessage(), result);
    }

    @PostMapping("/import")
    public ApiResponse<BatchImportResultVO> importExcel(@RequestParam("file") MultipartFile file) {
        BatchImportResultVO result = inboundService.importExcel(file);
        return ApiResponse.ok(result.getMessage(), result);
    }

    @GetMapping("/records")
    public ApiResponse<List<InboundRecordVO>> records(
            @RequestParam(required = false) String courierCompany,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(inboundService.listRecords(courierCompany, keyword));
    }
}
