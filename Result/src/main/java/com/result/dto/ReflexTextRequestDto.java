package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReflexTextRequestDto {
    private String groupTestCode;
    private String testCode;
    private String resultComment1;
    private String resultComment2;
    private String resultComment3;
    private String resultComment4;
    private String patientId;
    private String specimenNo;
    private String facilityId;
    private String userId;
    private String cancerRegisterYN;
    private RlTextResultDTO rlTextResultDTO;
    private String wsNo;
    private List<RlTextResultDTO> rlTextResultDTOList;
}
