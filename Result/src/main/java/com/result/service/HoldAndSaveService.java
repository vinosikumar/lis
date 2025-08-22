package com.result.service;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

import com.result.dto.CancelButtonFlowRequestDto;
import com.result.dto.HoldTabRequestDTO;
import com.result.dto.HoldTabResponseDTO;
import com.result.dto.InvestigationDTO;
import org.springframework.dao.DataAccessException;

public interface HoldAndSaveService {

	HoldTabResponseDTO getStatusHold(HoldTabRequestDTO holdTabRequestDTO)throws IOException, InterruptedException, ParseException;
	HoldTabResponseDTO getHoldTheSpecimen(HoldTabRequestDTO holdTabRequestDTO, String callingFunction) throws IOException,InterruptedException, ParseException;
	HoldTabResponseDTO saveResultEntry(HoldTabRequestDTO holdTabRequestDTO) throws IOException,InterruptedException,ParseException;
	void getRlSpecLockDetails(Object holdTabRequestDTO, String patientMode, String wsNo) throws IOException;
	void getPatHaadDetails(String patientId, String facilityId, String episodeType);
	Map<String, Integer> getRlNearExceedTat(String sectionCode) throws IOException, InterruptedException;
	List<String> getBloodGroupdRhesusCheck(HoldTabRequestDTO holdTabRequestDTO,
			InvestigationDTO investigationDTO) throws IOException, InterruptedException;

	String checkPreviousResultYn(Object holdRequestDTO, Object investigation) throws IOException, InterruptedException;
	void getUserDeptModifyResult(String facilityId, String user, String sectionCode, String languageId)
			throws IOException;

	Map<String, Object> cancelButtonFlow(CancelButtonFlowRequestDto requestDto) throws IOException, InterruptedException;
	String checkForBloodGroup(String vResultCommentCode) throws DataAccessException;
	String chechForRehsus(String vResultCommentCode) throws DataAccessException;

	Map<String, Object> getCategoryUsed(String facilityId, String sectionCode);
	void saveTrancsctionHold(HoldTabRequestDTO holdTabRequestDTO, String callingFunction) throws IOException, InterruptedException, ParseException;
	Map<String, Integer> getRlRequestHeaderDetails(String pStage, String sectionCode, String pTestCode, String pNearCrossCount);

	void updateSampleMarkerCode(String patientId, Long specimenNo, String anatomyUserMarkerCode, String facilityId, String wsNo, String userId);
}
