package com.result.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePatientMarkerDTO {
	private String patientId;
	private String testCode;
	private String numericResult;
	private String numericPrefix;
	private String resultCommentCode1;
	private String resultCommentDesc1;
	private String resultCommentCode2;
	private String resultCommentDesc2;
	private String resultCommentCode3;
	private String resultCommentDesc3;
	private String resultCommentCode4;
	private String resultCommentDesc4;
	private LocalDateTime specRegdDateTime;
	private Long specimenNo;
	private String facilityId;
	private String wsNo;
	private String currentUser;
}
