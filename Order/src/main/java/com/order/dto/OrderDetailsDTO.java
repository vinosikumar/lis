package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailsDTO {
    private String orderExistsYn;
    private String orderedFacilityId;
    private String languageId;
    private String patientId;
    private String facilityId;
    private String orderTypeCode;
    private String orderId;
    private String lErrorText;
    private String orderStatus;
    private String vValidYn;
    private String vOrderStatusType;
    private Map<String, Object> alertButtonMap;
    private String regPossibleBeforeCollYn;
    private Map<String, Object> orderDetails;
    private String episodeType;
    private String patientClass;
    private Long episodeNo;
    private Long specimenNo;
    private String ndSectionCode;
    private String wsNo;
}
