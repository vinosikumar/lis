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
public class FLRSaveTransactionDTO {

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
    private String wSNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime specimenRegisterDate;
    private String pHaadColor;
    private String callingFunction;
    private String pEncounterId;
    private String pHideDonarDtls;
    private String workGroupCode;
    private String servPanelInd;

}
