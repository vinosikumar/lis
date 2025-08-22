package com.result.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.result.model.RlTestCode;
import com.result.model.RlTestResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestigationDTO {

	private String groupCode;
	private String group;
	private String test;
	private String previousResult;
	private String previousNumeric;
	private String previousSpecimen;
	private String previousSpecimenRegistered;
	private String addWork;
	private String hc;
	private String colorCodeForGroup;
	private String colorCodeForTest;
	private String colorCodeForNumResult;
	private String completedNumericResultHighLowInd;
	private String completedNumericResult;
	private String completedNumericPrefix;
	private String colorCodeForTestReferredOut;
	private String status;
	private String numericPrefix;
	private String numericResult;
	private String resultCommentCode1;
	private String resultCommentCode2;
	private String resultCommentCode3;
	private String resultCommentCode4;
	private String resultCommentDesc1;
	private String resultCommentDesc2;
	private String resultCommentDesc3;
	private String resultCommentDesc4;
	private String releaseBy;
	private String resultCommentCriticalCheck;
	private String groupStatus;
	private String isTextEnable;
	private String highLowInd;
	private String ageRangeHighLowInd;
	private String facility;
	private String techStatus;
	private String deltaStatus;
	private String qltyStatus;
	private String cmntStatus;
	private String pathStatus;
	private String rsltStatus;
	private String ruleStatus;
	private String specRuleStatus;
	private String criticalValue;
    private String useEditorFeature;
	private boolean numericResultYn;
	private boolean criticalCheckIndicator;
	private boolean isTextBlockEnable;
	private boolean commentResult;
	private String modifiedYn;
	private Integer addWorkCount;
	private List<RlTextResultDTO> rlTextResultDTOList;
	private RlTestCode rlTestCode;
	private String ruleCode;
	private String reflexBeforeReleaseYn;
	/**
	 * Represents the method or technique used to perform the test (e.g., ELISA, PCR).
	 * Helps distinguish between different testing methodologies for the same test.
	 */
	private String testMethodCode;
	private String numericPrefix0;
	private String numericResult0;
	private String resultCommentCode10;
	private String resultCommentCode20;
	private String resultCommentCode30;
	private String resultCommentCode40;
	private String resultCommentDesc10;
	private String resultCommentDesc20;
	private String resultCommentDesc30;
	private String resultCommentDesc40;
	private String ndSatYn;
	private String ndImageDate;
	private List<ResultTextCodeDTO> resultText;
	private List<Map<String, Object>> resultComment;

	@JsonIgnore
	private  RlTestResult rlTestResult;
}
