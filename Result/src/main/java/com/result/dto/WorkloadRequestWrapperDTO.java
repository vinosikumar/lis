package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkloadRequestWrapperDTO {
    private String patientId;
    private String specimenNo;
    private String facilityId;
    private String sourceCode;
    private String sourceType;
    private String userId;
    private String wsNo;
    private String sectionCode;
    private String applicationVersion;
    private String languageId;
    private List<WorkloadRequestDTO> requestList;
    private boolean prioritySpecimen;
    private boolean requestCheckFlag;
	private String requestFlag;
}