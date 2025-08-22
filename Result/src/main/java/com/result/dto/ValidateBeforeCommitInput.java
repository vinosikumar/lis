package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidateBeforeCommitInput {
	private String ndIncludeSampleCategory;
	private String anatomyUserMarkerCode;
	private String oleBlockChangedYn;
	private String textBlockChangedYn;
	private String sensitivityBlockChangedYn;
	private Long specimenNo;
	private String facilityId;
	private String ndImageDate;
	private String patientId;
	private String remarkCode;
	private String remarkText;
	private String user;
	private String operatingFacilityId;
	private Long modifyLogSeqNo;
	private String wsNo;
	private String essentialYn;
	private String prevResultChangedYn;
	private String ndModifyResultYn;
	private String ndModifyFlagYn;
	private String status;
	private String ndAnalyzerResultYn;
	private String resultChangedYn;
	private String numericResult0;
	private String numericPrefix0;
	private String sectionCode;
	private String vMode;
	private String groupCode;
	private String sex;
	private String patienMarkeryN;
	private Integer pOrgMultiStg;
	private String ndUseEditorFeatureYn;
	private String languageId;
	private String assignTo;
	private String categoryCode;
	private String categoryYear;
	private String categoryNumber;
	private String performSiteCode;
	private String episodeType;
	private String priority; //also know as UrgentIndicator
	private String gender;
	private Integer totalAgeInDays;
	private List<InvestigationResultDTO> testCodes;
	private LocalDateTime specimenRegisterDate;
	private String modifyAbnormalResultYn;
    private List<RlTextResultDTO> rlTextResultDTOList;
	private String sourceCode;
	private String nationalityCode;
}
