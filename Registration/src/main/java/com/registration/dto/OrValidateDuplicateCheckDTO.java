package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrValidateDuplicateCheckDTO {

    private String patientId;
    private String vCatalogCode;
    private String vDuplBehind;
    private String vDuplBehindUnit;
    private String formattedDate;
    private Integer vDuplBehindPeriod;
    private String vDuplStat;
    private String vDuplAhead;
    private Integer vDuplAheadPeriod;
    private String vDuplAheadUnit;
    private String pTestDateTimeBehind;
    private String pVbStatus;
    private String pCatalogDescBehind;
    private String pOrderedPractBehind;
    private String pOrderStatusBehind;
    private String pEndDateTimeBehind;
    private String pVaStatus;
    private String pCatalogDescAhead;
    private String pOrderedPractAhead;
    private String pOrderStatusAhead;
    private String pEndDateTimeAhead1;
    private String pEndDateTimeAhead2;
    private String orderId;

}
