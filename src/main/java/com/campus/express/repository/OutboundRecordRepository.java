package com.campus.express.repository;

import com.campus.express.entity.OutboundRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboundRecordRepository extends JpaRepository<OutboundRecord, Long> {
}
