package com.result.service;

import com.result.dto.PreUpdateDTO;
import org.springframework.dao.DataAccessException;

import java.io.IOException;

public interface InvestigationDetailService {

	/**
	 * Handles the processing of a numeric result in the DetailBlockDTO. Equivalent
	 * to the PL/SQL procedure for processing numeric results. trigger name -
	 * WHEN-VALIDATE-ITEM (DETAILBLK.NUMERIC_RESULT)
	 * 
	 * This method: 1. Validates and normalizes the numeric result 2. Converts
	 * negative values to use a prefix instead 3. Checks rounding of decimals 4.
	 * Calculates the numeric result 5. Applies zero padding after the result 6.
	 * Gets age range in result 7. Performs critical review
	 *
	 * @param detailBlk      The DetailBlockDTO containing the numeric result to
	 *                       process
	 * @param roundDecimalYn Flag indicating whether to round decimals
	 * @param noOfDecimals   Number of decimal places to maintain
	 * @return A string containing any error message, or null if successful
	 */
	void handleNumericResult(String numericResult, String testCode, String languageId, String facilityId,
			String specimenNo, String sex, String age, String patientId);

	void whenValidateItem(String numericPrefix, String numericResult, String testCode,
						  String specimenNo, String facilityId, String sex, String age, String languageId, String patientId) throws IOException, InterruptedException;

	String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException;

	void preUpdate(PreUpdateDTO preUpdateDTO, String ndSectionCode, String facilityId, String userId, String modifySeqNo) throws IOException, InterruptedException;

	 void flPreUpdate(PreUpdateDTO flPreUpdateDTO, String ndSectionCode, String facilityId, String userId, String modifySeqNo) throws IOException, InterruptedException;

	String getLeadingZeros(String finalResult);

	String callCaNoteWeb(String lMode, String operatingFacilityId, String patientId, String specimenNo, String testCode, String userId, String languageId, String wsNo);
}
