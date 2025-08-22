package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsertAbnormalReviewDTO {
	private String patientId;
	private Long specimenNo;
	private String operatingFacilityId;
	private String sectionCode;
	private String assignTo;
	private LocalDateTime assignDateTime;
	private String categoryCode;
	private String categoryYear;
	private String categoryNumber;
	private String wsNo;
	private String performSiteCode;
	private String currentUser;
	private String urgentIndicator;
}
