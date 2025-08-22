package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderStatusSummary {
    private String orderStatusType;
    private Long count;
}