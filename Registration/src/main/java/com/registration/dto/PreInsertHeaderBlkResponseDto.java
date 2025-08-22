package com.registration.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreInsertHeaderBlkResponseDto {
	String extraCapies;
	String billSampleTaskYn;
	String customerCode;
	String orderTypeCode;
	Long encounterId;
	String patientClass;
	Integer pNextTransSeqNo;
	String customerTypeInd;
	String pSampleAnatomyEnteredYn;
	Date specRegDa;
	String mirrorNdAction;
	String ndOrderSpecYn;
	String cancelledYn;
	String billYn;
	String ndSpecTypeInitial;
	String tempSpNo;
	String donorSpecNo;
	String validYn;
	String statusCode;
	String orderStatusType;
	String specimenNo;
	String requestCheck;
	String requestCheckFlag;
}
