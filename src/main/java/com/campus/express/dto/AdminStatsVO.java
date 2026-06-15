package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminStatsVO {

    private long totalUsers;
    private long studentCount;
    private long facultyCount;
    private double studentFacultyRatio;
    private long todayLoginCount;
}
