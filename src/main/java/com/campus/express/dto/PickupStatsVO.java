package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PickupStatsVO {

    private long todayTotal;
    private long todaySuccess;
    private long todayFailed;
    private double successRate;
    private long codeMethodCount;
    private long phoneMethodCount;
}
