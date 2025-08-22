package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogResponseDTO {
    private String orderCatalogCode;
    private String servPanelInd;
    private String servPanelCode;
    private String chargingStage;
    private String errCode;
    private String sysMessageId;
    private String errorText;
}
