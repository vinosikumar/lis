package com.registration.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleTaskDtlDTO {
    private String sampleId;
    private String taskCode;
    private Long groupTaskSeq;
    private Integer blockSeq;
    private String taskInd;
    private String taskCompYn;
    private String slideLvlCode;
    private String currentUser;
    private String facilityId;
    private String workstationNo;
    private Long specimenNo;
} 