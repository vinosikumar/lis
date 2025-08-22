package com.result.dto;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class LevelOneReviewSaveRequestDTO {
	List<InvestigationDTO>  investigationDetailsList;
	@NotNull(message = "SpecimenNo can not be null")
	@NotBlank
	private String specimenNo;
	private String facilityId;
	private String user;
	private String sectionCode;
	private String modifyAbnormalResultYn;
	private String remarkText;
	private String patientId;
	private String billedYn;
	private String pblInstalled;
	private String callingForm;
	private String lockedBy;
	private String addedAtWsId;
	private String languageId;
	private String imageDate;
	private String sourceCode;
	private String sourceType;
	private String workCount;
	private String inhibitResponse;
	private String episodeType;
	private String testMethodCode;
	private String workStationNo;

}
