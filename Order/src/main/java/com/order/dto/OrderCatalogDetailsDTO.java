package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogDetailsDTO {
    private String orderCatalogCode;
    private String itemNarration;
    private Integer orderLineNum;
}
