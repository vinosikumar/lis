package com.result.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TechnicianReviewDTO {
	private String patientId;
	private Long specimenNo;
	private String operatingFacilityId;
	private String urgentIndicator;
	private String sectionCode;
	private String assignTo;
	private LocalDateTime assignDateTime;
	private String categoryCode;
	private String categoryYear;
	private String categoryNumber;
	private String wsNo;
	private String performSiteCode;
	private String currentUser;
}
