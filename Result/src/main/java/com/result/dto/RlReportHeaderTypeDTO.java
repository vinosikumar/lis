package com.result.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlReportHeaderTypeDTO {
	private Long specimenNo;
	private Date rlHdrSpecRegdDate;
	private String ndHospNo;
	private String episodeType;
	private String sourceCode;
	private String categoryCode;
	private String categoryYear;
	private String categoryNumber;
	private String donorSpecimenNo;
	private String urgentIndicator;
}
