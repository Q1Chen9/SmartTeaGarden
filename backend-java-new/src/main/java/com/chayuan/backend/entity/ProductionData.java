package com.chayuan.backend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductionData {
    private Integer id;
    private String productName;
    private Integer outputQuantity;
    private String unit;
    private String batchNumber;
    private String status;
    private LocalDateTime productionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}