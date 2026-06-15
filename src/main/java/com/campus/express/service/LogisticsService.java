package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.LogisticsDetailVO;
import com.campus.express.dto.LogisticsQueryRequest;
import com.campus.express.dto.TrajectoryNodeVO;
import com.campus.express.entity.ExpressPackage;
import com.campus.express.entity.LogisticsInfo;
import com.campus.express.entity.LogisticsTrajectory;
import com.campus.express.entity.MailingOrder;
import com.campus.express.entity.User;
import com.campus.express.enums.UserIdentity;
import com.campus.express.repository.ExpressPackageRepository;
import com.campus.express.repository.LogisticsInfoRepository;
import com.campus.express.repository.LogisticsTrajectoryRepository;
import com.campus.express.repository.MailingOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final LogisticsInfoRepository logisticsInfoRepository;
    private final LogisticsTrajectoryRepository trajectoryRepository;
    private final MailingOrderRepository mailingOrderRepository;
    private final ExpressPackageRepository expressPackageRepository;

    public LogisticsDetailVO query(LogisticsQueryRequest request, User currentUser) {
        LogisticsInfo info = findLogistics(request)
                .orElseThrow(() -> new BusinessException("未查询到物流信息，请确认单号是否正确或包裹是否已揽收"));

        checkAccess(info, currentUser);
        return buildDetail(info);
    }

    public LogisticsDetailVO getByTrackingNumber(String trackingNumber, User currentUser) {
        LogisticsInfo info = logisticsInfoRepository.findByTrackingNumber(trackingNumber)
                .orElseGet(() -> buildFromInboundPackage(trackingNumber));
        if (info == null) {
            throw new BusinessException("未查询到物流信息，请确认单号是否正确或包裹是否已揽收");
        }
        checkAccess(info, currentUser);
        return buildDetail(info);
    }

    public List<LogisticsDetailVO> myLogistics(User currentUser) {
        List<LogisticsDetailVO> result = new ArrayList<>();

        logisticsInfoRepository.findBySenderId(currentUser.getId())
                .forEach(info -> result.add(buildDetail(info)));

        expressPackageRepository.findAll().stream()
                .filter(p -> currentUser.getPhone().equals(p.getRecipientPhone()))
                .forEach(p -> {
                    LogisticsInfo info = buildFromInboundPackage(p.getTrackingNumber());
                    if (info != null) {
                        result.add(buildDetail(info));
                    }
                });

        return result;
    }

    private Optional<LogisticsInfo> findLogistics(LogisticsQueryRequest request) {
        if (StringUtils.hasText(request.getTrackingNumber())) {
            return logisticsInfoRepository.findByTrackingNumber(request.getTrackingNumber())
                    .or(() -> Optional.ofNullable(buildFromInboundPackage(request.getTrackingNumber())));
        }
        if (StringUtils.hasText(request.getOrderNumber())) {
            return logisticsInfoRepository.findByOrderNumber(request.getOrderNumber());
        }
        if (StringUtils.hasText(request.getPhoneLastFour())) {
            List<LogisticsInfo> list = logisticsInfoRepository.findByReceiverPhoneEndingWith(request.getPhoneLastFour());
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
        return Optional.empty();
    }

    private LogisticsInfo buildFromInboundPackage(String trackingNumber) {
        Optional<ExpressPackage> pkgOpt = expressPackageRepository.findByTrackingNumber(trackingNumber);
        if (pkgOpt.isEmpty()) {
            return null;
        }
        ExpressPackage pkg = pkgOpt.get();
        LogisticsInfo info = new LogisticsInfo();
        info.setTrackingNumber(pkg.getTrackingNumber());
        info.setReceiverPhone(pkg.getRecipientPhone());
        info.setCurrentStatus(InboundService.statusLabel(pkg.getStatus()));
        info.setLastUpdated(pkg.getInboundTime());
        return info;
    }

    private void checkAccess(LogisticsInfo info, User user) {
        if (user.getIdentity() == UserIdentity.ADMIN) {
            return;
        }
        boolean isSender = info.getSenderId() != null && info.getSenderId().equals(user.getId());
        boolean isReceiver = info.getReceiverPhone() != null && info.getReceiverPhone().equals(user.getPhone());

        if (!isSender && !isReceiver) {
            Optional<MailingOrder> order = mailingOrderRepository.findByTrackingNumber(info.getTrackingNumber());
            if (order.isPresent() && order.get().getSenderId().equals(user.getId())) {
                return;
            }
            Optional<ExpressPackage> pkg = expressPackageRepository.findByTrackingNumber(info.getTrackingNumber());
            if (pkg.isPresent() && user.getPhone().equals(pkg.get().getRecipientPhone())) {
                return;
            }
            throw new BusinessException("无权查询该物流信息");
        }
    }

    private LogisticsDetailVO buildDetail(LogisticsInfo info) {
        List<TrajectoryNodeVO> trajectory;
        if (info.getId() != null) {
            trajectory = trajectoryRepository.findByLogisticsInfoIdOrderByOperatorTimeDesc(info.getId())
                    .stream().map(this::toNode).toList();
        } else {
            trajectory = List.of(TrajectoryNodeVO.builder()
                    .status(info.getCurrentStatus())
                    .location("校园驿站")
                    .description("包裹当前状态：" + info.getCurrentStatus())
                    .operatorTime(info.getLastUpdated())
                    .build());
        }

        return LogisticsDetailVO.builder()
                .trackingNumber(info.getTrackingNumber())
                .orderNumber(info.getOrderNumber())
                .currentStatus(info.getCurrentStatus())
                .lastUpdated(info.getLastUpdated() != null ? info.getLastUpdated() : LocalDateTime.now())
                .trajectory(trajectory)
                .build();
    }

    private TrajectoryNodeVO toNode(LogisticsTrajectory t) {
        return TrajectoryNodeVO.builder()
                .status(t.getStatus())
                .location(t.getLocation())
                .description(t.getDescription())
                .operatorTime(t.getOperatorTime())
                .build();
    }
}
