package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlInterfaceTestValidationDTO {
    private String catalogCode;
    private String servPanelInd;
    private String blngSrvcCode;
    private String chargeStage;
    private String exclInclInd;
    private String preappYn;
    private String chargeBasedYn;
    private String overrideAllowedYn;
    private String sysMessageId;
    private String errorCode;
    private String errorText;

}