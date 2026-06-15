package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class LogisticsDetailVO {

    private String trackingNumber;
    private String orderNumber;
    private String currentStatus;
    private LocalDateTime lastUpdated;
    private List<TrajectoryNodeVO> trajectory;
}
