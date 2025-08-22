package com.result.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class FlrTransactionContextDTO {
    private String ndIntervalTestYn;
    private String ndPrintResultYn;
    private int ndInsertSpecimenForPrint;
    private String lShouldPrintYn;
    private String lSpecimenNo;
    private String facilityId;
    private String vPrintYn;
    private String pPrintResultYn;
    private String sectionCode;
    private String lPatientId;
    private String languageId;
    private String userId;
    private ValidationRequestDTO validationRequestDTO;
    private List<InvestigationResultDTO> testCodes;
    private String episodeType;
    private String useSectionWordYn;
    private String orderId;
    private String orderTypeCode;
    private Date vDate;
    private int ndBloodCounter;
    private String encounterId;
    private String lSpecialtyCode;
    private String lPatientClass;
    private String functionId;
    private Map<String, Object> result;
    private String ndInsertTechnicalReviewYn;
    private int ndInsertTech;
    private String applicationVersion;
    private String ndHmcYn;
    private String lvMessageRefId;
    private String ndInsertAbnormalReviewYn;
    private int ndInsertAbn;
    private String ndInsertNormalReviewYn;
    private int ndInsertNor;
    private String l_cursor_block;
    private String pBillErrorYn;
    private String pHaadColor;
    private String callingFunction;
    private String pHideDonarDtperformSiteCode;
    private String pEncounterId;
    private String pHideDonarDtls;
    private String workGroupCode;
    private String performSiteCode;
    private CategoryDetailsViewDTO categoryDetailsViewDTO;
    private String ndDonarSpecimenYN;
    private int ndSpecimenCount;
    private String assignTo;
    private String workStationNo;



    // Getters and setters
}
