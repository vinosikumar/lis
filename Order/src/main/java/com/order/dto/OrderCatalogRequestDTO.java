package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogRequestDTO {
    private String moduleId;
    private String itemCode;
    private String episodeType;
    private String languageId;
}