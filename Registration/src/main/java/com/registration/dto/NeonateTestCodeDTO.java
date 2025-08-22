package com.registration.dto;

import lombok.Data;

@Data
public class NeonateTestCodeDTO {
    private String motherPatientId;
    private String motherEpisodeType;
    private String neonateTestCode;
    private String specimenTypeCode;
    private String status;
    private String errorText;
} 