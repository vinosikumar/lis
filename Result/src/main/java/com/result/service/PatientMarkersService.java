package com.result.service;

import com.result.dto.SectionResult;

import java.util.List;
import java.util.Map;

public interface PatientMarkersService {

    String checkPatientExists(String patientId, String languageId);

    List<Map<String, Object>> getAllSectionCodes(String facilityId, String userId, String languageId);

    String getLbPatMasterYn();

    Map<String, Object> getTestCodeDescription(String testCode, String languageId);

    Map<String, Object> getSectionDescription(String sectionCode, String facilityId, String languageId);

    Map<String, Object> getRefPatientDetails(String patientId, String languageId);

    Map<String, Object> getPatientDetails(String patientId, String languageId);

    Map<String, Object> getNationalityDescription(String nationalityCode, String languageId);

    SectionResult setUserSection(String userId, String facilityId);

    Map<String, Object> formInit(String patientId, String userId, String facilityId, String languageId, String testCode);

	/**
	 * FORM NAME : RLIPATMK
	 * Pre-query logic to validate and assign the patient ID.
	 * <p>
	 * - If `ndPatientId` is null or blank, throws error code RL7618. - Otherwise,
	 * assigns `ndPatientId` to `patientId`.
	 *
	 * @param ndPatientId the input value for ND_PATIENT_ID (from the UI or form)
	 * @param languageId  the user's language ID used for localized error messages
	 * @return the validated patient ID (copied from ndPatientId)
	 * @throws BusinessException if the patient ID is null or blank
	 */
	String preQueryPatientId(String ndPatientId, String languageId);

	/**
	 * FORM NAME : RLIPATMK
	 * Trigger Name : WHEN-VALIDATE-ITEM(ND_PATIENT_ID) Validates a patient ID and
	 * its associated details.
	 * <p>
	 * - If the patient ID is null or blank, throws SY1470.<br>
	 * - If patient details indicate inactive status, throws RL1037.<br>
	 * - If patient ID check fails, throws RL3094.
	 *
	 * @param patientId  the patient ID to validate
	 * @param languageId the language ID for localized error messages
	 * @return
	 */
	boolean validatePatient(String patientId, String languageId);
}
