package com.registration.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleTaskHdrDTO {
    private String sampleId;
    private Integer blockSeq;
    private String taskCode;
    private Long transSeq;
    private String taskInd;
    private String taskCompYn;
    private String slideLvlCode;
    private String anatomySlideNo;
    private String currentUser;
    private String facilityId;
    private String workstationNo;
    private String specimenNo;
} 