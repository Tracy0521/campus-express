package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.PackagePreviewVO;
import com.campus.express.dto.PickupStatsVO;
import com.campus.express.dto.PickupVerifyRequest;
import com.campus.express.dto.VerificationLogVO;
import com.campus.express.entity.ExpressPackage;
import com.campus.express.entity.OutboundRecord;
import com.campus.express.entity.VerificationLog;
import com.campus.express.enums.PackageStatus;
import com.campus.express.enums.VerificationMethod;
import com.campus.express.enums.VerificationResult;
import com.campus.express.repository.ExpressPackageRepository;
import com.campus.express.repository.OutboundRecordRepository;
import com.campus.express.repository.VerificationLogRepository;
import com.campus.express.util.PickupCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PickupService {

    private static final int VALID_DAYS = 14;

    private final ExpressPackageRepository packageRepository;
    private final VerificationLogRepository logRepository;
    private final OutboundRecordRepository outboundRecordRepository;
    private final PickupCodeUtil pickupCodeUtil;

    public PackagePreviewVO previewByCode(String pickupCode) {
        ExpressPackage pkg = findByPickupCode(pickupCode);
        return buildPreview(pkg, "取件码匹配成功");
    }

    public PackagePreviewVO previewByPhone(String phone) {
        List<ExpressPackage> list = packageRepository.findByRecipientPhoneAndStatus(phone, PackageStatus.PENDING_PICKUP);
        if (list.isEmpty()) {
            throw new BusinessException("未找到待取件包裹");
        }
        return buildPreview(list.get(0), "手机号匹配成功");
    }

    @Transactional
    public PackagePreviewVO verify(PickupVerifyRequest request, Long operatorId) {
        ExpressPackage pkg;
        VerificationMethod method;

        if (request.getMethod() == VerificationMethod.PHONE || StringUtils.hasText(request.getPhone())) {
            method = VerificationMethod.PHONE;
            List<ExpressPackage> list = packageRepository.findByRecipientPhoneAndStatus(
                    request.getPhone(), PackageStatus.PENDING_PICKUP);
            if (list.isEmpty()) {
                saveLog(null, request.getPhone(), method, VerificationResult.FAILED, operatorId, "未找到待取件包裹");
                throw new BusinessException("未找到待取件包裹");
            }
            pkg = list.get(0);
        } else {
            method = VerificationMethod.PICKUP_CODE;
            if (!StringUtils.hasText(request.getPickupCode())) {
                throw new BusinessException("请输入取件码");
            }
            pkg = findByPickupCode(request.getPickupCode());
        }

        if (pkg.getStatus() == PackageStatus.PICKED_UP) {
            saveLog(pkg, null, method, VerificationResult.FAILED, operatorId, "重复取件");
            throw new BusinessException("该包裹已取件，请勿重复操作");
        }

        if (isExpired(pkg)) {
            pkg.setStatus(PackageStatus.TIMEOUT_PENDING_RETURN);
            packageRepository.save(pkg);
            saveLog(pkg, null, method, VerificationResult.FAILED, operatorId, "已超时");
            throw new BusinessException("包裹已超过14天有效期，已触发退回流程，无法核验");
        }

        if (method == VerificationMethod.PICKUP_CODE
                && !pickupCodeUtil.matches(pkg.getPickupCodeEncrypted(), request.getPickupCode())) {
            saveLog(pkg, null, method, VerificationResult.FAILED, operatorId, "取件码错误");
            throw new BusinessException("取件码错误，请核对后重新输入");
        }

        pkg.setStatus(PackageStatus.PICKED_UP);
        pkg.setPickedUpTime(LocalDateTime.now());
        packageRepository.save(pkg);

        OutboundRecord outbound = new OutboundRecord();
        outbound.setPackageId(pkg.getId());
        outbound.setTrackingNumber(pkg.getTrackingNumber());
        outbound.setOperatorId(operatorId);
        outboundRecordRepository.save(outbound);

        saveLog(pkg, null, method, VerificationResult.SUCCESS, operatorId, null);

        PackagePreviewVO vo = buildPreview(pkg, "快递 " + pkg.getTrackingNumber() + " 核验成功，取件完成！");
        vo.setCanVerify(false);
        vo.setStatus(PackageStatus.PICKED_UP);
        vo.setStatusLabel(InboundService.statusLabel(PackageStatus.PICKED_UP));
        return vo;
    }

    public List<VerificationLogVO> todayLogs() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return logRepository.findByVerifyTimeBetweenOrderByVerifyTimeDesc(start, end)
                .stream()
                .map(this::toLogVO)
                .toList();
    }

    public PickupStatsVO todayStats() {
        List<VerificationLog> logs = logRepository.findByVerifyTimeBetweenOrderByVerifyTimeDesc(
                LocalDate.now().atStartOfDay(), LocalDate.now().plusDays(1).atStartOfDay());
        long success = logs.stream().filter(l -> l.getResult() == VerificationResult.SUCCESS).count();
        long failed = logs.size() - success;
        long codeCount = logs.stream().filter(l -> l.getMethod() == VerificationMethod.PICKUP_CODE).count();
        long phoneCount = logs.stream().filter(l -> l.getMethod() == VerificationMethod.PHONE).count();
        double rate = logs.isEmpty() ? 0 : (double) success / logs.size() * 100;

        return PickupStatsVO.builder()
                .todayTotal(logs.size())
                .todaySuccess(success)
                .todayFailed(failed)
                .successRate(Math.round(rate * 100.0) / 100.0)
                .codeMethodCount(codeCount)
                .phoneMethodCount(phoneCount)
                .build();
    }

    @Transactional
    public int processTimeoutPackages() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(VALID_DAYS);
        List<ExpressPackage> expired = packageRepository.findByStatusAndInboundTimeBefore(
                PackageStatus.PENDING_PICKUP, deadline);
        for (ExpressPackage pkg : expired) {
            pkg.setStatus(PackageStatus.TIMEOUT_PENDING_RETURN);
        }
        packageRepository.saveAll(expired);
        return expired.size();
    }

    private ExpressPackage findByPickupCode(String code) {
        return packageRepository.findAll().stream()
                .filter(p -> pickupCodeUtil.matches(p.getPickupCodeEncrypted(), code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("取件码错误，请核对后重新输入"));
    }

    private boolean isExpired(ExpressPackage pkg) {
        return ChronoUnit.DAYS.between(pkg.getInboundTime(), LocalDateTime.now()) >= VALID_DAYS;
    }

    private void saveLog(ExpressPackage pkg, String phone, VerificationMethod method,
                         VerificationResult result, Long operatorId, String remark) {
        VerificationLog log = new VerificationLog();
        if (pkg != null) {
            log.setPackageId(pkg.getId());
            log.setTrackingNumber(pkg.getTrackingNumber());
            log.setRecipientName(pkg.getRecipientName());
            log.setRecipientPhone(pkg.getRecipientPhone());
        } else if (StringUtils.hasText(phone)) {
            log.setRecipientPhone(phone);
        }
        log.setVerifierId(operatorId);
        log.setMethod(method);
        log.setResult(result);
        log.setRemark(remark);
        logRepository.save(log);
    }

    private PackagePreviewVO buildPreview(ExpressPackage pkg, String message) {
        boolean expired = isExpired(pkg);
        boolean canVerify = pkg.getStatus() == PackageStatus.PENDING_PICKUP && !expired;
        return PackagePreviewVO.builder()
                .id(pkg.getId())
                .trackingNumber(pkg.getTrackingNumber())
                .courierCompany(pkg.getCourierCompany())
                .recipientName(pkg.getRecipientName())
                .maskedPhone(InboundService.maskPhone(pkg.getRecipientPhone()))
                .storageLocation(pkg.getStorageLocation())
                .status(pkg.getStatus())
                .statusLabel(InboundService.statusLabel(pkg.getStatus()))
                .inboundTime(pkg.getInboundTime())
                .canVerify(canVerify)
                .message(message)
                .build();
    }

    private VerificationLogVO toLogVO(VerificationLog log) {
        return VerificationLogVO.builder()
                .id(log.getId())
                .trackingNumber(log.getTrackingNumber())
                .recipientName(log.getRecipientName())
                .maskedPhone(InboundService.maskPhone(log.getRecipientPhone()))
                .method(log.getMethod())
                .methodLabel(log.getMethod() == VerificationMethod.PICKUP_CODE ? "取件码" : "手机号")
                .verifyTime(log.getVerifyTime())
                .result(log.getResult())
                .resultLabel(log.getResult() == VerificationResult.SUCCESS ? "成功" : "失败")
                .build();
    }
}
