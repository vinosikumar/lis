package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServPanelDetailsResponseDTO {
    private String str;
    private String chargeBasedYN;
    private Double totalAmount;
    private Double patientPayableAmount;
    private String exclInclIndicator;
    private String preApprovalYN;
    private Double patientPaidAmount;
    private String chargedYN;
    private String patientBilledYN;
    private String errorLevel;
    private String systemMessageId;
    private String errorText;
}
