package com.result.service;

import com.result.dto.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

public interface LevelOneReviewService {
	HoldTabResponseDTO getWhenButtonPressed(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException, ParseException;
    void updateSampleMarkerCode(String patientId, Long specimenNo, String anatomyUserMarkerCode, String facilityId, String wsNo, String userId);
    void deleteFromReview(Long specimenNo, String facilityId, String patientId, String languageId);
    void insertSmsInterface(String sectionCode, String facilityId, String specimenNo, String patientId, String languageId, String userId, String wsNo);
    Map<String, Boolean> hideDonorDetails(String ndDonorSpecimenYn);
    void updateUserInputRecGroup(String recName, String userId, String functionName, String currentDate, String specimenNo, String patientId, String groupTestCode,
                                 String testCode, String techReviewYn, String pathReviewYn,
                                 String userTechReviewYn, String userPathReviewYn, String mode);

    Boolean isModifiedIndicatorVisible(Long specimenNo, String facilityId);

    int countPendingSpecimen(String workgroupCode, String assignTo, Long specimenNo,
                             String facilityId, String sectionCode, String patientId,
                             String categoryCode, String categoryYear, String categoryNumber);
    ValidationRequestDTO computeResultByFormula(ValidationRequestDTO computeRequestDTO) throws IOException, InterruptedException;

    String checkClinicalComments(String op, String val, String comment1, String comment2, String comment3);
    void getCheckSetupForViewImgBut(String sectionCode, String specimenNo,String facilityId);
    void addFieldProperties(Map<String, Boolean> result, String fieldName, Boolean visible, Boolean enable);
    Map<String, Object> whenButtonPressed (SaveTransactionDTO saveTransactionDTO, String callingFunction) throws IOException, InterruptedException, ParseException;

    Map<String, Object> criticalReview(String mode, String testCode, String sex, Integer ageInDays,
                                       Double numericResult, String numericPrefix, Optional<String> parameterStopCriStr,
                                       String facilityId, String specimenNo, String status, String criticalValueYn);

    void deltaReviewComment(String patientId, String testCode, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4, Date specimenRegisteredDate, String facilityId, String userId, String wsNo);

    void updateIntervalTest(Long testSpecimenNo, String groupTestCode, String testCode, String status,
                            String mode, String facilityId, Long specimenNo);

    void insertResultLog(String patientId, Long specimenNo, String groupTestCode,
                         String testCode, String sectionCode, String statInd,
                         String numericPrefix, String numericResult, String resultComment,
                         String resultStatus, String facilityId, String wsNo, String userId);

}