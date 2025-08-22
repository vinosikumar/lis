package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceStringDetailsResponseDTO {
    private String billingServiceCode;
    private String rateChargeIndicator;
    private String exclusionInclusionIndicator;
    private String preapprovalRequired;
    private String exclusionInclusionActionIndicator;
    private String reasonCode;
    private Integer serviceQuantity;
    private String errorLevel;
    private String systemMessageId;
    private String errorText;
}

