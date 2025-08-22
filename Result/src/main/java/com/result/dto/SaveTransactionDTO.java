package com.result.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaveTransactionDTO {

    private String specimenNo;
    private String patientId;
    private String numericResult;
    private String facilityId;
    private String applicationVersion;
    private List<InvestigationResultDTO> testCodes;
    private String performSiteCode;
    private String sectionCode;
    private String episodeType;
    private String orderId;
    private String orderTypeCode;
    private String encounterId;
    private String languageId;
    private String sourceType;
    private String status;
    private String userId;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime specimenRegisterDate;
    private String modifiedCode;
    private String modifiedText;
    private String histologicalMarkerCode;
    private String histologicalMarkerDesc;
    private List<ClinicalCommentDTO> clinicalHistory;
    private boolean prioritySpecimen;
    private List<NotifyRecord> notifyRecords;
    private InvestigationResultDTO testCodeDto;
    private String workStationNo;
    private String pEncounterId;
    private String workGroupCode;

    private String gender;
    private Integer totalAgeInDays;
    private String nationalityCode;
    private String sourceCode;
}
