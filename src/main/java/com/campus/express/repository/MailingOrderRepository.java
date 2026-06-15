package com.campus.express.repository;

import com.campus.express.entity.MailingOrder;
import com.campus.express.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MailingOrderRepository extends JpaRepository<MailingOrder, Long> {

    Optional<MailingOrder> findByOrderNumber(String orderNumber);

    List<MailingOrder> findBySenderIdOrderByCreatedAtDesc(Long senderId);

    List<MailingOrder> findBySenderIdAndOrderStatusNot(Long senderId, OrderStatus status);

    Optional<MailingOrder> findByTrackingNumber(String trackingNumber);
}
