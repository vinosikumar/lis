package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveTransactionInputDTO {
	// HEADERBLK fields
	private String specimenNo;
	private String patientId;
	private String episodeType;
	private String ndPrintResultYn; // also from HEADERBLK

	// PARAMETER fields
	private String pBillErrorYn;
	private String pCommittedYn;
	private String pFacilityId;
	private String pLanguageId;
	private String pUserId;
	private String pRespId;
	private String pMultiSiteYn;
	private String pMultiLangYn;
	private String pWsNo;
	private String pModuleId;
	private String pFunctionId;
	private String pBarScanCheck;
	private Integer pBarManRea;
	private Integer pSmsNotifDepFaci;
	private String pVersion;
	private Integer pNearCrossedTat;

	// SYSTEM fields
	private int systemMessageLevel;

	// MIRROR fields
	private String mirrorNdIntervalTestYn;
	private Integer mirrorNdInsertSpecimenForPrint;
	private Integer mirrorNdBloodCounter;
	private String mirrorNdHmcYn;
	private Integer mirrorNdInsertTech;
	private Integer mirrorNdInsertAbn;
	private Integer mirrorNdInsertNor;
	private Integer mirrorInfectionCounter;

	// DETAILBLK fields
	private String ndNumericResult;
	private String numericResult;

	// Global and additional fields
	private String ndUpdReqHdrYn;
	private String useSectionWordYn;
	private String ndInsertTechnicalReviewYn;
	private String ndInsertAbnormalReviewYn;
	private String ndInsertNormalReviewYn;
	private String ndOrInterfaceYn;
	private String globalResonCode;
	private String globalRemarks;
	private String globalIsOk;
	private String globalRemarksRequired;
	private String globalRspNo;
	private String orderId;
	private String orderTypeCode;
	private String callingForm;
	private boolean formSuccess;
	private String ndDobLegend;
}