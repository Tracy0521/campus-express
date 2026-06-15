package com.campus.express.repository;

import com.campus.express.entity.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {

    List<VerificationLog> findByVerifyTimeBetweenOrderByVerifyTimeDesc(LocalDateTime start, LocalDateTime end);
}
