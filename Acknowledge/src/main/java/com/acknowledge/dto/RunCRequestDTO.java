package com.acknowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RunCRequestDTO {
	private String progName;
	private String type;
	private int noReprintLabels;
	private String userId;
	private String password;
	private String connectString;
	private String specimenNo;
	private String sectionCode;
	private String wsNo;
	private String facilityId;
	private String languageId;
	private String categoryNumber;
	private String ndPrintSpecLabelForCatgYn;
	private String ndSpecGenYn;
	private String ndCategoryUsedYn;
	private String categoryCode;

}