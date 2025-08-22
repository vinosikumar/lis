package com.result.dto;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ValidateBeforeCommitDetailBlockDTO {
	private List<InvestigationDetailsDTO> investigationDetailsList;
	private String status;
	private String techStatus;
	private String deltaStatus;
	private String qualityStatus;
	private String commentStatus;
	private String resultStatus;
	private String pathStatus;
	private String markedTechStatus;
	private String markedPathStatus;
	private String ndOldStatus;
	private String releasedById;
	private Date releasedDate;
	private String reviewedById;
	private Date reviewedDate;
	private String resultReleaseTypeIndicator;
	private String ndSelectedReleaseTypeIndicator;
	private String numericPrefix;
	private String numericPrefixOld;
	private String numericResult;
	private String numericResultOld;
	private String resultCommentCode1;
	private String resultCommentDescription1;
	private String resultCommentDescription2;
	private String resultCommentDescription3;
	private String resultCommentDescription4;
	private String resultCommentCode2;
	private String resultCommentCode3;
	private String resultCommentCode4;
	private String modifiedResult;
	private String ndAnalyzerResult;
	private String textBlock;
	private String ndUseEditorFeature;
	private String ndNoteType;
	private String referred;
	private String testCode;
	private String groupTestCode;
	private String ndTestMethodCode;
	private String testMethodCode;
	private String essential;
	private String specimenNumber;
	private String patientId;
	private String ruleStatus;
	private String rulePathReviewType;
	private String ndModifyFlag;
	private String ndModifyResult;
	private String ndInsertTechnicalReview;
	private String ndInsertAbnormalReview;
	private String ndInsertNormalReview;
	private String pinCode;
	private String ndImageDate;
	private String completedNumericPrefix;
	private String test;
	private String remarkText;
	private String remarkCode;
	private String modifyComponentsInd;
}
