package com.campus.express.service;

import com.campus.express.entity.ExpressPackage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void sendPickupNotification(ExpressPackage pkg, String pickupCode) {
        log.info("[模拟短信] 收件人 {}({}) 您有快递已到驿站，取件码：{}，存放位置：{}",
                pkg.getRecipientName(), pkg.getRecipientPhone(), pickupCode, pkg.getStorageLocation());
    }

    public void sendMailingNotification(String phone, String orderNumber) {
        log.info("[模拟通知] 用户 {} 寄件订单 {} 已提交", phone, orderNumber);
    }
}
