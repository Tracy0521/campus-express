package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.*;
import com.campus.express.entity.*;
import com.campus.express.enums.OrderStatus;
import com.campus.express.enums.PaymentStatus;
import com.campus.express.enums.UserIdentity;
import com.campus.express.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class MailingService {

    private final MailingOrderRepository orderRepository;
    private final AddressBookRepository addressBookRepository;
    private final MailingTemplateRepository templateRepository;
    private final CourierCompanyRepository courierCompanyRepository;
    private final LogisticsInfoRepository logisticsInfoRepository;
    private final LogisticsTrajectoryRepository trajectoryRepository;
    private final NotificationService notificationService;

    public CostEstimateVO estimate(CostEstimateRequest request) {
        CourierCompany company = courierCompanyRepository.findByName(request.getCourierCompany())
                .orElseThrow(() -> new BusinessException("快递公司不存在"));
        if (request.getItemWeight() > company.getMaxWeight()) {
            throw new BusinessException("物品重量超出该快递公司限制，请调整");
        }
        BigDecimal cost = company.getBaseRate()
                .add(company.getWeightRate().multiply(BigDecimal.valueOf(request.getItemWeight())))
                .setScale(2, RoundingMode.HALF_UP);
        return CostEstimateVO.builder()
                .courierCompany(company.getName())
                .itemWeight(request.getItemWeight())
                .estimatedCost(cost)
                .build();
    }

    @Transactional
    public MailingOrderVO createOrder(Long senderId, String senderPhone, MailingOrderRequest request) {
        CourierCompany company = courierCompanyRepository.findByName(request.getCourierCompany())
                .orElseThrow(() -> new BusinessException("快递公司不存在"));
        if (request.getItemWeight() > company.getMaxWeight()) {
            throw new BusinessException("物品重量超出该快递公司限制，请调整");
        }
        if (request.getRecipientAddress() == null || request.getRecipientAddress().length() < 5) {
            throw new BusinessException("地址识别不完整，请手动补充");
        }

        BigDecimal cost = company.getBaseRate()
                .add(company.getWeightRate().multiply(BigDecimal.valueOf(request.getItemWeight())))
                .setScale(2, RoundingMode.HALF_UP);

        MailingOrder order = new MailingOrder();
        order.setOrderNumber(generateOrderNumber());
        order.setSenderId(senderId);
        order.setRecipientName(request.getRecipientName());
        order.setRecipientPhone(request.getRecipientPhone());
        order.setRecipientAddress(request.getRecipientAddress());
        order.setItemName(request.getItemName());
        order.setItemWeight(request.getItemWeight());
        order.setDeclaredValue(request.getDeclaredValue());
        order.setCourierCompany(request.getCourierCompany());
        order.setServiceType(request.getServiceType());
        order.setEstimatedCost(cost);
        order.setActualCost(cost);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setOrderStatus(OrderStatus.PENDING_PAYMENT);
        orderRepository.save(order);

        if (Boolean.TRUE.equals(request.getSaveAsTemplate())) {
            saveTemplate(senderId, request);
        }

        notificationService.sendMailingNotification(senderPhone, order.getOrderNumber());
        return toVO(order);
    }

    @Transactional
    public MailingOrderVO payOrder(Long senderId, Long orderId) {
        MailingOrder order = getOwnedOrder(senderId, orderId);
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("订单已取消");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessException("订单已支付");
        }
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setOrderStatus(OrderStatus.PENDING_COLLECTION);
        String trackingNumber = "MJ" + System.currentTimeMillis() + ThreadLocalRandom.current().nextInt(100, 999);
        order.setTrackingNumber(trackingNumber);
        orderRepository.save(order);

        createInitialLogistics(order);
        return toVO(order);
    }

    @Transactional
    public MailingOrderVO cancelOrder(Long senderId, Long orderId) {
        MailingOrder order = getOwnedOrder(senderId, orderId);
        if (order.getOrderStatus() != OrderStatus.PENDING_PAYMENT
                && order.getOrderStatus() != OrderStatus.PENDING_COLLECTION) {
            throw new BusinessException("当前状态不可取消");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }
        orderRepository.save(order);
        return toVO(order);
    }

    public List<MailingOrderVO> myOrders(Long senderId) {
        return orderRepository.findBySenderIdOrderByCreatedAtDesc(senderId)
                .stream().map(this::toVO).toList();
    }

    public MailingOrderVO getOrder(Long senderId, Long orderId) {
        return toVO(getOwnedOrder(senderId, orderId));
    }

    public List<CourierCompany> listCouriers() {
        return courierCompanyRepository.findAll();
    }

    public List<AddressBook> listAddresses(Long userId) {
        return addressBookRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public AddressBook saveAddress(Long userId, AddressBook address) {
        address.setUserId(userId);
        return addressBookRepository.save(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        AddressBook address = addressBookRepository.findById(addressId)
                .orElseThrow(() -> new BusinessException("地址不存在"));
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        addressBookRepository.delete(address);
    }

    public List<MailingTemplate> listTemplates(Long userId) {
        return templateRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public MailingTemplate saveTemplate(Long userId, MailingOrderRequest request) {
        MailingTemplate template = new MailingTemplate();
        template.setUserId(userId);
        template.setTemplateName(request.getTemplateName() != null ? request.getTemplateName() : "常用模板");
        template.setRecipientName(request.getRecipientName());
        template.setRecipientPhone(request.getRecipientPhone());
        template.setRecipientAddress(request.getRecipientAddress());
        template.setItemName(request.getItemName());
        template.setCourierCompany(request.getCourierCompany());
        return templateRepository.save(template);
    }

    @Transactional
    public void deleteTemplate(Long userId, Long templateId) {
        MailingTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在"));
        if (!template.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        templateRepository.delete(template);
    }

    private void createInitialLogistics(MailingOrder order) {
        LogisticsInfo info = new LogisticsInfo();
        info.setTrackingNumber(order.getTrackingNumber());
        info.setOrderNumber(order.getOrderNumber());
        info.setSenderId(order.getSenderId());
        info.setReceiverPhone(order.getRecipientPhone());
        info.setCurrentStatus("已揽收");
        logisticsInfoRepository.save(info);

        LogisticsTrajectory node = new LogisticsTrajectory();
        node.setLogisticsInfoId(info.getId());
        node.setStatus("已揽收");
        node.setLocation("校园驿站");
        node.setDescription("快递员已揽收");
        node.setOperatorTime(LocalDateTime.now());
        trajectoryRepository.save(node);
    }

    private MailingOrder getOwnedOrder(Long senderId, Long orderId) {
        MailingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getSenderId().equals(senderId)) {
            throw new BusinessException("无权查看该订单");
        }
        return order;
    }

    private String generateOrderNumber() {
        return "MO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private MailingOrderVO toVO(MailingOrder order) {
        return MailingOrderVO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .recipientAddress(order.getRecipientAddress())
                .itemName(order.getItemName())
                .itemWeight(order.getItemWeight())
                .declaredValue(order.getDeclaredValue())
                .courierCompany(order.getCourierCompany())
                .serviceType(order.getServiceType())
                .estimatedCost(order.getEstimatedCost())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .paymentMethod(order.getPaymentMethod())
                .trackingNumber(order.getTrackingNumber())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
