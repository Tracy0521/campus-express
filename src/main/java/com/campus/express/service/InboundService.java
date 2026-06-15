package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.*;
import com.campus.express.entity.ExpressPackage;
import com.campus.express.entity.User;
import com.campus.express.enums.PackageStatus;
import com.campus.express.repository.ExpressPackageRepository;
import com.campus.express.repository.UserRepository;
import com.campus.express.util.PickupCodeUtil;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InboundService {

    private final ExpressPackageRepository packageRepository;
    private final UserRepository userRepository;
    private final PickupCodeUtil pickupCodeUtil;
    private final NotificationService notificationService;

    @Transactional
    public InboundResultVO register(InboundRequest request) {
        if (packageRepository.existsByTrackingNumber(request.getTrackingNumber())) {
            throw new BusinessException("快递单号 " + request.getTrackingNumber() + " 已存在，不能重复录入");
        }

        String recipientName = request.getRecipientName();
        if (!StringUtils.hasText(recipientName)) {
            recipientName = userRepository.findByPhone(request.getRecipientPhone())
                    .map(User::getName)
                    .orElse(recipientName);
        }

        String pickupCode = pickupCodeUtil.generateCode();
        ExpressPackage pkg = new ExpressPackage();
        pkg.setTrackingNumber(request.getTrackingNumber());
        pkg.setCourierCompany(request.getCourierCompany());
        pkg.setRecipientName(recipientName);
        pkg.setRecipientPhone(request.getRecipientPhone());
        pkg.setStorageArea(request.getStorageArea());
        pkg.setStorageShelf(request.getStorageShelf());
        pkg.setStorageLevel(request.getStorageLevel());
        pkg.setPickupCodeEncrypted(pickupCodeUtil.encrypt(pickupCode));
        pkg.setStatus(PackageStatus.PENDING_PICKUP);
        packageRepository.save(pkg);

        notificationService.sendPickupNotification(pkg, pickupCode);
        pkg.setNotificationSent(true);
        packageRepository.save(pkg);

        String message = "快递单号 " + request.getTrackingNumber() + " 入库成功，取件码为 " + pickupCode;
        return InboundResultVO.builder()
                .trackingNumber(request.getTrackingNumber())
                .pickupCode(pickupCode)
                .message(message)
                .build();
    }

    @Transactional
    public BatchImportResultVO batchRegister(List<InboundRequest> requests) {
        int success = 0;
        int fail = 0;
        for (InboundRequest req : requests) {
            try {
                register(req);
                success++;
            } catch (Exception e) {
                fail++;
            }
        }
        return BatchImportResultVO.builder()
                .successCount(success)
                .failCount(fail)
                .message("成功导入 " + success + " 条，失败 " + fail + " 条")
                .build();
    }

    @Transactional
    public BatchImportResultVO importExcel(MultipartFile file) {
        List<InboundRequest> list = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                InboundRequest req = new InboundRequest();
                req.setTrackingNumber(getCellString(row.getCell(0)));
                req.setCourierCompany(getCellString(row.getCell(1)));
                req.setRecipientPhone(getCellString(row.getCell(2)));
                req.setRecipientName(getCellString(row.getCell(3)));
                req.setStorageArea(getCellString(row.getCell(4)));
                req.setStorageShelf(getCellString(row.getCell(5)));
                req.setStorageLevel(getCellString(row.getCell(6)));
                if (StringUtils.hasText(req.getTrackingNumber())) {
                    list.add(req);
                }
            }
        } catch (Exception e) {
            throw new BusinessException("Excel 解析失败：" + e.getMessage());
        }
        return batchRegister(list);
    }

    public List<InboundRecordVO> listRecords(String courierCompany, String keyword) {
        Specification<ExpressPackage> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(courierCompany)) {
                predicates.add(cb.equal(root.get("courierCompany"), courierCompany));
            }
            if (StringUtils.hasText(keyword)) {
                Predicate tracking = cb.like(root.get("trackingNumber"), "%" + keyword + "%");
                predicates.add(tracking);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return packageRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "inboundTime"))
                .stream()
                .map(this::toRecordVO)
                .filter(vo -> !StringUtils.hasText(keyword) || matchesKeyword(vo, keyword))
                .toList();
    }

    private boolean matchesKeyword(InboundRecordVO vo, String keyword) {
        return vo.getTrackingNumber().contains(keyword)
                || (vo.getPickupCode() != null && vo.getPickupCode().contains(keyword));
    }

    private InboundRecordVO toRecordVO(ExpressPackage pkg) {
        String pickupCode = pickupCodeUtil.decrypt(pkg.getPickupCodeEncrypted());
        return InboundRecordVO.builder()
                .id(pkg.getId())
                .trackingNumber(pkg.getTrackingNumber())
                .courierCompany(pkg.getCourierCompany())
                .recipientName(pkg.getRecipientName())
                .recipientPhone(pkg.getRecipientPhone())
                .maskedPhone(maskPhone(pkg.getRecipientPhone()))
                .pickupCode(pickupCode)
                .storageLocation(pkg.getStorageLocation())
                .status(pkg.getStatus())
                .statusLabel(statusLabel(pkg.getStatus()))
                .inboundTime(pkg.getInboundTime())
                .build();
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    public static String statusLabel(PackageStatus status) {
        return switch (status) {
            case PENDING_PICKUP -> "待取件";
            case PICKED_UP -> "已取件";
            case TIMEOUT_PENDING_RETURN -> "超时待退回";
            case RETURNED -> "已退回";
        };
    }

    private String getCellString(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.getStringCellValue().trim();
    }
}
