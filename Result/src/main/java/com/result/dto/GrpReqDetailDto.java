package com.result.dto;

public class GrpReqDetailDto {
	private int recNum;
	private String groupTestCode;
	private String testCode;

	public GrpReqDetailDto(int recNum, String groupTestCode, String testCode) {
		this.recNum = recNum;
		this.groupTestCode = groupTestCode;
		this.testCode = testCode;
	}

	public int getRecNum() {
		return recNum;
	}

	public void setRecNum(int recNum) {
		this.recNum = recNum;
	}

	public String getGroupTestCode() {
		return groupTestCode;
	}

	public void setGroupTestCode(String groupTestCode) {
		this.groupTestCode = groupTestCode;
	}

	public String getTestCode() {
		return testCode;
	}

	public void setTestCode(String testCode) {
		this.testCode = testCode;
	}
}
