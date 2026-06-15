package com.campus.express.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BatchImportResultVO {

    private int successCount;
    private int failCount;
    private String message;
}
