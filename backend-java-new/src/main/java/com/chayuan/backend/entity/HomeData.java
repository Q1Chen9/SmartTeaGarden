package com.chayuan.backend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeData {
    private Integer id;
    private String category;
    private String name;
    private String value;
    private String unit;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}