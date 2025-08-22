package com.acknowledge.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyRequestDTO {

    private List<Map<String, String>> investigationListMap;
    private String facilityId;
    private String patientId;
    private String specimenNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime specimenRegDateTime;
    private String categoryCode;
    private String userId;
    private String workStationNo;
    private String sectionCode;
    private Boolean smInstallationTabCheck;
    private String categoryYear;
    private String categoryNumber;
    private String languageId;
    private String orderId;
    private String orderTypeCode;
    private String assignTo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime specCollnDateTime;
    private boolean prioritySpecimen;
    private String applicationVersion;
}