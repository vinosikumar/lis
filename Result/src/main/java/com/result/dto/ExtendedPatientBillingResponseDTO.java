package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtendedPatientBillingResponseDTO {
    private Integer baseQty;
    private Double baseRate;
    private Double additionalFactor;
    private Double baseChargeAmount;
    private Double grossChargeAmount;
    private Double discountAmount;
    private Double netChargeAmount;
    private Double discountPercentage;
    private String errorCode;
    private String systemMessageId;
    private String errorText;
}
