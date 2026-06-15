package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TrajectoryNodeVO {

    private String status;
    private String location;
    private String description;
    private LocalDateTime operatorTime;
}
