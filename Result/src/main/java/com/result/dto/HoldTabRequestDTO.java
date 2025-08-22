package com.result.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@AllArgsConstructor
public class HoldTabRequestDTO {
	List<InvestigationDTO> investigationDetailsList;
	
	@NotNull(message = "User cannot be Null")
	private String user;
	private String facilityId;
	@NotNull(message = "Specimen No cannot be Null")
	private String specimenNo;
	@NotNull(message = "patient Id cannot be null")
	private String patientId;
	private String functionId;
	private String sectionCode;
	private String languageId;
	private String episodeType;
	private String callingForm;
	private String imageDate;
	private String remarkText;
	private String remarkCode;
	private String billYn;
	private String pBlInstalled;
	private String version;
	private String workGroupCode;
	private String inhibitResponse;
	private List<ClinicalCommentDTO> comments;
	private String performSiteCode;
	private String histologicalMarkerCode;
	private String histologicalMarkerDesc;
	private List<NotifyRecord> notifyRecords;
	private String callingFunction;
	private String modifyAbnormalResultYn;
	private String lockedBy;
	private String addedAtWsId;
	private String sourceCode;
	private String sourceType;
	private String workCount;
	private boolean prioritySpecimen;
	private String workStationNo;
}
