package com.registration.dto;

import lombok.Data;

@Data
public class NeonateMotherPatientDTO {
    private String motherPatientId;
    private String motherPatientName;
    private String status;
    private String errorText;
    private String motherEpisodeType;
} 