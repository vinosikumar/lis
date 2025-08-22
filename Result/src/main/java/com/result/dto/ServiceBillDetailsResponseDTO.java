package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceBillDetailsResponseDTO {
    private String dayTypeCode;
    private String dayTypeDesc;
    private String timeTypeCode;
    private String timeTypeDesc;
    private Integer baseQty;
    private Double baseRate;
    private Double addlFactor;
    private Double baseChargeAmt;
    private Double grossChargeAmt;
    private Double discAmt;
    private Double netChargeAmt;
    private Double discPerc;
    private Double patGrossChargeAmt;
    private Double patDiscAmt;
    private Double patNetChargeAmt;
    private Double custGrossChargeAmt;
    private Double custDiscAmt;
    private Double custNetChargeAmt;
    private String splitInd;
    private Double currAvailed;
    private String creditAuthRef;
    private String exclInclInd;
    private String preappYn;
    private Double patPaidAmt;
    private String errCode;
    private String sysMessageId;
    private String errorText;
}


