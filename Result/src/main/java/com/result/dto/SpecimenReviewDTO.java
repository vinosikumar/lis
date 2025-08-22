package com.result.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpecimenReviewDTO {
	private Long specimenNo;
	private String patientId;
	private String sectionCode;
	private String inputReviewFailureInd;
	private String episodeType;
	private Date specRegdDateTime;
	private Integer specTestRuleCount;
	private String facilityId;
	private String wsNo;
	private String currentUser;
}
