package com.registration.service;

import com.registration.dto.ServPanelDetailsRequestDTO;
import com.registration.dto.TestCodesDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;

import com.registration.dto.SubmitRegistrationRequestDTO;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Service interface for handling registration-related operations.
 */
public interface RegistrationService {


    /**
     * Retrieves registration details based on the provided parameters.
     *
     * @param facilityId         The ID of the facility associated with the registration.
     * @param specimenNo         The unique identifier for the specimen.
     * @param languageId         The language ID for localization.
     * @param applicationVersion The application version of the client making the request.
     * @return A map containing combined order and patient details.
     * @throws IOException          If an I/O error occurs during API calls.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    Map<String, Object> getRegistrationDetails(
        String facilityId,
        String specimenNo,
        String languageId,
        String applicationVersion,
        String userId,
        String callingForm,
        String workStationNo
    ) throws IOException, InterruptedException;

  /**
   * Retrieves registration details based on the provided parameters specifically for acknowledgment
   * scenarios.
   *
   * @param facilityId         The ID of the facility associated with the registration.
   * @param specimenNo         The unique identifier for the specimen.
   * @param languageId         The language ID for localization.
   * @param applicationVersion The application version of the client making the request.
   * @return A map containing combined order and patient details, tailored for acknowledgment
   * scenarios.
   * @throws IOException          If an I/O error occurs during API calls.
   * @throws InterruptedException If the operation is interrupted during processing.
   */
  Map<String, Object> getRegistrationDetailsAck(
      String facilityId,
      String specimenNo,
      String languageId,
      String applicationVersion,
      String callingForm
  ) throws IOException, InterruptedException;


  List<Map<String, Object>> getAllSpecimensForAcknowledgeAndVerify(String facilityId, String userId,
      String sectionCode, String performSiteCode, String languageId, Pageable pageable)
      throws IOException, InterruptedException, ParseException;

  List<Map<String, Object>> getAllSpecimensSortedByPatientName(String facilityId, String userId,
      String sectionCode,
      String performSiteCode, String languageId, Pageable pageable, String sortOrder
  ) throws IOException, InterruptedException, ParseException;

    Map<String, Object> postCommitValidation(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException;

  void intervalTestsButtonPressed(TestCodesDTO testCodeLists, String specimenNo,
      String specCollDateTime, String facilityId, String sectionCode, String applicationVersion,
      String userId, String languageId, String orderId, String orderTypeCode) throws IOException, InterruptedException;

   void populateIntervalBlock(List<TestCodesDTO> testCodesDTOList, SubmitRegistrationRequestDTO registrationRequest) throws IOException, InterruptedException ;

  String getSpecimenDescription(String specimenTypeCode, String languageId);

  void submitRegistration(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException, ParseException;

  Map<String, String> getRequestDetailStatus(String specimenNo, String patientId, String testCode,
      String facilityId);

  SubmitRegistrationRequestDTO commitFormProc(SubmitRegistrationRequestDTO registrationRequest, String languageId)
      throws IOException, InterruptedException, ParseException;

  List<Map<String, String>> getPreviousDateForPatient(String patientId, String specimenNo,
      String facilityId, String sectionCode, LocalDateTime specRegdDateTime);

  Map<String, String> getSpecimenDetailsForResultEntry(Long specimenNo);

  void validateAndCompareDates(String specRegdDateTime, String specRecdDateTime, String languageId) throws DateTimeParseException;

  void validatespecRecDates(String specRecdDateTime, String specColltdDateTime, String languageId);

  Map<String, String> checkPromtResultAndDateStatus(
      String testCode, String languageId, String numericResult);

  void saveVerifyData(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException,InterruptedException;
  Map<String, Object> getScreenUnitDetails(String specimenNo, String facilityId);
  String getOperationalModules(String facilityId);
  void updateProcedureCoding(String patientId, Long specimenNo, String testCode, String facilityId, String reqDetOrTestResult, String hmcYn);
  Map<String, Object> blInterfaceErrorHandler(ServPanelDetailsRequestDTO requestDTO);
  Map<String, Object> interfaceCheckInstall(String facilityId);

  void whenValidateItemPerformSiteCode(String facilityId, String languageId, String sectionCode, String performSiteCode, String userId) throws IOException, InterruptedException;

  String getCurrentDate(String currentTime);
  
  void whenValidateItemTestCode(List<TestCodesDTO> testCodeLists, String languageId);
  Map<String, String> checkBlInterfaceInstalled(String facilityId);
  void insertIntoTemp(Long specimenNo, String facilityId, LocalDateTime specColltdDateTime, String userId);

  Map<String, Object> getSpecimenTypeDesc(String specimenTypeCode, String languageId);
  List<Map<String, String>> previousDate(String patientId, String specimenNo, String sectionCode, LocalDateTime specRegDate) throws DataAccessException;
  String runC(String programName, String lType, Integer noReprintLabels, String testCode, String facilityId,
          String sectionCode, String sourceType, String sourceCode, String userId, String specimenNo,
          String languageId, String wsNo) throws IOException, InterruptedException;

  void removeReleasedTestCodesFromRegistration(SubmitRegistrationRequestDTO registrationRequestDTO);

  void validateNumericPrefix (List<TestCodesDTO> testCodesDTOS, String sectionCode, String languageId);

  void checkConfidentialAccess(String callingForm, String userId, String testCode, String sectionCode, String facilityId, String languageId) throws DataAccessException;
  void validateTestCodes(List<TestCodesDTO> testCodes,String languageId);
  void validateNumericResult(List<TestCodesDTO> testCodesDTOS, String sectionCode, String languageId);
}
