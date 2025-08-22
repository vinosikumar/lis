package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SampleAssignmentDto {
	private String orderId;
	private Integer orderLineNum;
	private Integer orderLineSeqNum;
	private String testCode;
	private String sampleId;
	private String anatomySampleId;
	private int sampleAlreadyAssigned;
	private String anatomyCode;
	private String tissueDesc;
	private String fixativeCode;
	private Long noOfBlocks;
	private Long specimenNo;
	private String facilityId;
	private String sectionCode;
	private String urgencyIndicator;
	private String consultantCode;
	private String assignTo;
	private String wsNo;
	private String userId;
	private int seqNo;
}
