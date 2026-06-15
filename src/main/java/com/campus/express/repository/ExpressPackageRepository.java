package com.campus.express.repository;

import com.campus.express.entity.ExpressPackage;
import com.campus.express.enums.PackageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExpressPackageRepository extends JpaRepository<ExpressPackage, Long>, JpaSpecificationExecutor<ExpressPackage> {

    Optional<ExpressPackage> findByTrackingNumber(String trackingNumber);

    boolean existsByTrackingNumber(String trackingNumber);

    List<ExpressPackage> findByRecipientPhoneAndStatus(String phone, PackageStatus status);

    List<ExpressPackage> findByStatusAndInboundTimeBefore(PackageStatus status, LocalDateTime time);
}
