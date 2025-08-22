package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckResultStatusDTO {
	private Integer specimenNo;
	private String patientId;
	private String groupTestCode;
	private String testCode;
	private String status;
	private String pathStatus;
	private String essentialYn;
	private String resultNullYn;
	private String prevResultChangedYn;
	private String ndModifyResultYn;
	private String ndModifyFlagYn;
	private String ndAnalyzerResultYn;
	private String resultChangedYn;
}
