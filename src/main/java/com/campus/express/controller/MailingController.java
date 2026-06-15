package com.campus.express.controller;

import com.campus.express.common.ApiResponse;
import com.campus.express.dto.*;
import com.campus.express.entity.AddressBook;
import com.campus.express.entity.CourierCompany;
import com.campus.express.entity.MailingTemplate;
import com.campus.express.security.SecurityUtils;
import com.campus.express.service.MailingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mailing")
@RequiredArgsConstructor
public class MailingController {

    private final MailingService mailingService;

    @GetMapping("/couriers")
    public ApiResponse<List<CourierCompany>> couriers() {
        return ApiResponse.ok(mailingService.listCouriers());
    }

    @PostMapping("/estimate")
    public ApiResponse<CostEstimateVO> estimate(@Valid @RequestBody CostEstimateRequest request) {
        return ApiResponse.ok(mailingService.estimate(request));
    }

    @PostMapping("/orders")
    public ApiResponse<MailingOrderVO> create(@Valid @RequestBody MailingOrderRequest request) {
        var user = SecurityUtils.getCurrentUser();
        MailingOrderVO order = mailingService.createOrder(user.getId(), user.getPhone(), request);
        return ApiResponse.ok("寄件订单提交成功，订单号：" + order.getOrderNumber(), order);
    }

    @GetMapping("/orders")
    public ApiResponse<List<MailingOrderVO>> myOrders() {
        return ApiResponse.ok(mailingService.myOrders(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<MailingOrderVO> getOrder(@PathVariable Long id) {
        return ApiResponse.ok(mailingService.getOrder(SecurityUtils.getCurrentUserId(), id));
    }

    @PostMapping("/orders/{id}/pay")
    public ApiResponse<MailingOrderVO> pay(@PathVariable Long id) {
        MailingOrderVO order = mailingService.payOrder(SecurityUtils.getCurrentUserId(), id);
        return ApiResponse.ok("支付成功", order);
    }

    @PostMapping("/orders/{id}/cancel")
    public ApiResponse<MailingOrderVO> cancel(@PathVariable Long id) {
        MailingOrderVO order = mailingService.cancelOrder(SecurityUtils.getCurrentUserId(), id);
        return ApiResponse.ok("订单已取消", order);
    }

    @GetMapping("/addresses")
    public ApiResponse<List<AddressBook>> addresses() {
        return ApiResponse.ok(mailingService.listAddresses(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/addresses")
    public ApiResponse<AddressBook> saveAddress(@RequestBody AddressBook address) {
        return ApiResponse.ok(mailingService.saveAddress(SecurityUtils.getCurrentUserId(), address));
    }

    @DeleteMapping("/addresses/{id}")
    public ApiResponse<Void> deleteAddress(@PathVariable Long id) {
        mailingService.deleteAddress(SecurityUtils.getCurrentUserId(), id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/templates")
    public ApiResponse<List<MailingTemplate>> templates() {
        return ApiResponse.ok(mailingService.listTemplates(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/templates")
    public ApiResponse<MailingTemplate> saveTemplate(@RequestBody MailingOrderRequest request) {
        return ApiResponse.ok(mailingService.saveTemplate(SecurityUtils.getCurrentUserId(), request));
    }

    @DeleteMapping("/templates/{id}")
    public ApiResponse<Void> deleteTemplate(@PathVariable Long id) {
        mailingService.deleteTemplate(SecurityUtils.getCurrentUserId(), id);
        return ApiResponse.ok("删除成功", null);
    }
}
