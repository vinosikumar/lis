package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FetchAndCheckDTO {
	private int recNum;
	private String groupTestCode;
	private String testCode;
	private String status;
	private String pathStatus;
	private String essentialYn;
	private String resultNullYn;
	private int specimenNo;
	private String patientId;

	public FetchAndCheckDTO(int recNum, String groupTestCode, String testCode, String resultNullYn) {
		this.recNum = recNum;
		this.groupTestCode = groupTestCode;
		this.testCode = testCode;
		this.resultNullYn = resultNullYn;
		// Set other fields to default values (null or 0)
		this.status = null;
		this.pathStatus = null;
		this.essentialYn = null;
		this.specimenNo = 0;
		this.patientId = null;
	}
}
