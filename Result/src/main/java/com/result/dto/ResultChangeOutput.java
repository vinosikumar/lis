package com.result.dto;

import java.time.LocalDateTime;

public class ResultChangeOutput {
	private LocalDateTime testReviewedDate;
	private int abnormalTests;
	private int releasedTests;

	public ResultChangeOutput() {
		this.testReviewedDate = null;
		this.abnormalTests = 0;
		this.releasedTests = 0;
	}

	public LocalDateTime getTestReviewedDate() {
		return testReviewedDate;
	}

	public void setTestReviewedDate(LocalDateTime testReviewedDate) {
		this.testReviewedDate = testReviewedDate;
	}

	public int getAbnormalTests() {
		return abnormalTests;
	}

	public void setAbnormalTests(int abnormalTests) {
		this.abnormalTests = abnormalTests;
	}

	public int getReleasedTests() {
		return releasedTests;
	}

	public void setReleasedTests(int releasedTests) {
		this.releasedTests = releasedTests;
	}
}
