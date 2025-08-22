package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BillDetailsExtPatientResponseDTO {
    private Integer baseQty;
    private Double baseRate;
    private Double addlFactor;
    private Double baseChargeAmt;
    private Double grossChargeAmt;
    private Double discAmt;
    private Double netChargeAmt;
    private Double discPerc;
    private String errCode;
    private String sysMessageId;
    private String errorText;
}
