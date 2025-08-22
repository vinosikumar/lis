package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for sample details used in insert operations.
 * Values should be set from UI inputs or context rather than hardcoded defaults.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleDetailsDTO {
    private Long facilityId;
    private String specimenNo;
    private Long sampleId;
    private String sectionCode;
    private String user;
    private String wsNo;
}