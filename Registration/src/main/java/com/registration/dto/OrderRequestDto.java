package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {
    private String orderId;
    private String specimenNo;
    private String patientId;
    private String sectionCode;
    private String facilityId;
    private String orderTypeCode;
    private String orderComment;
    private String userId;
    private String performSiteCode;
    private String applicationVersion;
    private String ndLocAccessType;
    private String languageId;
    private List<ClinicalCommentDTO> comments;
    private String wsId;
}
