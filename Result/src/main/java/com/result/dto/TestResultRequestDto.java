package com.result.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestResultRequestDto {
	String patientId;
	String testCode;
	String specimenNo;
	String vMode;
	String groupCode;
	String status;
	Date testReviewdDate;
	int recName;
}
