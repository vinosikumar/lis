package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidationContext {
    String orderId;
    String orderExistsYn;
    String orderTypeCode;
    String patientId;
    String consultantCode;
    String episodeNumber;
    String orderedFacilityId;
    String performSiteCode;
    String patientClass;
    LocalDateTime vStartDateTime;
    String orderStatus;
    String episodeType;
}
