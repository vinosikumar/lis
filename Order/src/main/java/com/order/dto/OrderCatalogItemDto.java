package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderCatalogItemDto {
    private String orderCatalogCode;
    private String itemNarration;
}