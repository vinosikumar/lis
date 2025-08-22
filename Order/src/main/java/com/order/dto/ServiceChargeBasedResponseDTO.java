package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceChargeBasedResponseDTO {
    private String servPanelInd;
    private String servPanelCode;
    private String errCode;
    private String sysMessageId;
    private String errorText;
}