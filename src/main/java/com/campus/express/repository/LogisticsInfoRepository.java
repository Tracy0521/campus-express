package com.campus.express.repository;

import com.campus.express.entity.LogisticsInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LogisticsInfoRepository extends JpaRepository<LogisticsInfo, Long> {

    Optional<LogisticsInfo> findByTrackingNumber(String trackingNumber);

    Optional<LogisticsInfo> findByOrderNumber(String orderNumber);

    List<LogisticsInfo> findBySenderId(Long senderId);

    List<LogisticsInfo> findByReceiverPhoneEndingWith(String phoneSuffix);
}
