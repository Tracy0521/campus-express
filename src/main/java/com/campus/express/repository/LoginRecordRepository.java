package com.campus.express.repository;

import com.campus.express.entity.LoginRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface LoginRecordRepository extends JpaRepository<LoginRecord, Long> {

    long countByLoginDate(LocalDate date);
}
