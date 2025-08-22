package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckPreviousResultInputDTO {
	private String numericPrefix;
	private String numericPrefix0;
	private String numericResult;
	private String numericResult0;
	private String resultCommentCode1;
	private String resultCommentCode10;
	private String resultCommentCode2;
	private String resultCommentCode20;
	private String resultCommentCode3;
	private String resultCommentCode30;
	private String resultCommentCode4;
	private String resultCommentCode40;
	private String resultCommentDesc1;
	private String resultCommentDesc10;
	private String resultCommentDesc2;
	private String resultCommentDesc20;
	private String resultCommentDesc3;
	private String resultCommentDesc30;
	private String resultCommentDesc4;
	private String resultCommentDesc40;

	// Additional flags and parameters
	private String ndSatYn;
	private String specimenNo;
	private String testCode;
	private String facilityId;
	private String ndImageDate;
}
