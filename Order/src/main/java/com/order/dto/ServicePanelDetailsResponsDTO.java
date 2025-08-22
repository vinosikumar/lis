package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelDetailsResponsDTO {

    private String panelStr;
    private String chargeBasedYn;
    private Double totalAmount;
    private Double patientPayableAmount;
    private String exclInclInd;
    private String preAppYn;
    private Double patientPaidAmount;
    private String chargedYn;
    private String patientBilledYn;
    private String errorLevel;
    private String sysMessageId;
    private String billingServiceCode;
    private String rateChargeIndicator;
    private String exclusionInclusionIndicator;
    private String preapprovalRequired;
    private String exclusionInclusionActionIndicator;
    private String reasonCode;
    private String serviceQuantity;
    private String SystemMessageId;
    private String ErrorText;


}
