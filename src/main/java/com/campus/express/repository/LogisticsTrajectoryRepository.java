package com.campus.express.repository;

import com.campus.express.entity.LogisticsTrajectory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogisticsTrajectoryRepository extends JpaRepository<LogisticsTrajectory, Long> {

    List<LogisticsTrajectory> findByLogisticsInfoIdOrderByOperatorTimeDesc(Long logisticsInfoId);
}
