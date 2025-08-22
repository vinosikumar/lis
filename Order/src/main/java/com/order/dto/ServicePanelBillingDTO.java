package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelBillingDTO {
    private String chargeBasedYn;
    private String excludedItem;
    private String overrideAllowedYn;
    private String preappReqd;
    private String errCode;
    private String sysMessageId;
    private String errorText;
}

