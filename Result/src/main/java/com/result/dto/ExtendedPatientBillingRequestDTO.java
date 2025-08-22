package com.result.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtendedPatientBillingRequestDTO {
    private String facilityId;
    private String moduleId;
    private String episodeType;
    private String patientId;
    private String billingGroupId;
    private String customerCode;
    private String billingClassCode;
    private Date chargeDateTime;
    private String nationalityCode;
    private String orderItem;
    private String servicePanelInd;
    private String servicePanelCode;
    private Integer serviceQuantity;
    private Double chargeAmount;
}
