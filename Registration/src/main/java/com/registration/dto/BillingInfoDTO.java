package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BillingInfoDTO {

    private String lBilledYn;
    private Long lGrossCharge;
    private Long lNetCharge;
    private Long lEffectiveCharge;
    private Long lDiscountPercent;
    private Long lAddlBlngFactor;
    private Long lBaseRate;
    private String lBlngServCode;
    private Long lDiscountValue;
    private String lBlngServPanelInd;
    private String lBlngServDept;
    private String lBillTestYn;
    private Integer vMaxNum;
    private String mStatus;

}