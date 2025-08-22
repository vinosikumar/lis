package com.result.service;

import com.result.dto.*;
import org.springframework.dao.DataAccessException;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

public interface ValidationAndReflexTests {

	Map<String, String> validateSpecRule(String testCode, String vMode,String facilityId, String userId, String wsNo)
			throws IOException, InterruptedException;

	ValidateAndReflexDTO whenButtonPressed(ValidationRequestDTO validationRequestDTO, String callingFunction)
			throws IOException, InterruptedException, ParseException;

	String checkResultNullNew(String patientId, String specimenNo, String facilityId, InvestigationResultDTO testCodeAndGroupCode, String testCode, String groupTestCode) throws IOException, InterruptedException;

	Map<String, String> preliminaryReview(InvestigationResultDTO investigationRequestDTO, String vMode, String testCode,
			String sectionCode, String facilityId, String sex, ValidationRequestDTO validationRequestDTO)
			throws IOException, InterruptedException;

	Map<String, Object> getApplyTestRules(String testCode, String specimenNo, String patientId, String vMode,
			ValidationRequestDTO validationRequestDTO, InvestigationResultDTO testCodeAndGroupCode, String callingFunction)
			throws IOException, InterruptedException, ParseException;

	String checkResultNull(String patientId, String specimenNo, String facilityId, InvestigationResultDTO testCodeAndGroupCode, String testCode, String groupTestCode) throws IOException, InterruptedException;
	String checkSecondaryResultNull(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException;

	ValidationRequestDTO rlDeriveFor2ndLevelReview(ValidationRequestDTO computeRequestDTO);

	String checkRoundOfDecimal(String formulaString, String roundDecimal, int vNoOfDecimal);

	Map<String, Object> getBloodRhesusAntibody() throws IOException, InterruptedException;
	void rlFunction(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException;
	void rlDerive(ValidationRequestDTO validationRequestDTO);
	Map<String, Object> getSectionDesc(String sectionCode, String facilityId) throws IOException, InterruptedException;

	Map<String, Object> getTestCodeDescFromRlTestCode(String testCode) throws IOException, InterruptedException;

	String checkSignificantDecimalDigits(double vNumericResult, double vNoOfDecimal, int vSignificantDigits);

	void checkFormulaString(String vParam, ValidationRequestDTO validationRequestDTO, String testCode, String userId, String numericResult,String formulaFunction) throws DataAccessException;

	Double calculateFormulaString(int vTestResult, String userId);

	String checkPreviousResult(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException;

	Map<String, Object> viewReflexReviewDetailsAlert(String userId, String languageId) throws IOException;

	Map<String, String> pathReviewService(String vMode, String numericResultYn, String pathReviewYn,
			String highValueTechnician, String lowValueTechnician, String numResult);

	ValidateAndReflexDTO flrWhenButtonPressed(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException;
	ValidateAndReflexDTO slrWhenButtonPressed(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException;

	Map<String, Object> whenAlertBoxClickedYes(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException;

	/**
	 * Evaluates a mathematical expression represented as a string. Supports
	 * conversion of square brackets to parentheses for expression grouping. Logs
	 * evaluation steps and handles arithmetic exceptions such as division by zero.
	 *
	 * @param expression The mathematical expression to evaluate. Example: "2 + [3 *
	 *                   4]"
	 * @return The result of the evaluated expression as a double. Returns 0.0 if an
	 *         error occurs.
	 */
	Double calc(String expression);
	Map<String, Object> getAgeRanges(String testCode, String testMethodCode, int intervalSeqNo, String sex, int age, String facilityId);

	void updatePathReviewStatusOnListChange(ViewReflexReviewHdrDTO viewReflexReviewHdrDTO);


	void rlInsertPromptResultText(String facilityId, String specimenNo, String patientId, String sectionCode, String groupTestCode, String testCode, String functionId, ValidationRequestDTO validationRequestDTO);

	void insertRlReferredRequest(String tCode, String lGroupTestYn, String vCancelledYn, ValidationRequestDTO validationRequestDTO);

	void insertValidateTestsRg(ValidateTestRgDTO validateTestRgDTO);
}
