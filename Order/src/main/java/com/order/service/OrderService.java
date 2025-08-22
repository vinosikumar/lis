package com.order.service;

import com.order.dto.BlInterfaceDetailsDTO;
import com.order.dto.ClinicalDescriptionDTO;
import com.order.dto.ClinicalTextDto;
import com.order.dto.WhenListChangedDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * The interface Order service.
 */
public interface OrderService {
  /**
   * Populate specimen details map.
   *
   * @param facilityId         the facility id
   * @param specimenId         the specimen id
   * @param languageId         the language id
   * @param applicationVersion the application version
   * @return the map
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> populateSpecimenDetails(String facilityId, Long specimenId, String languageId, String applicationVersion, String workStationNo) throws IOException, InterruptedException;

  /**
   * Gets order details.
   *
   * @param paramForFacility   the param for facility
   * @param specimenId         the specimen id
   * @param orderId            the order id
   * @param languageId         the language id
   * @param orderTypeCode      the order type code
   * @param applicationVersion the application version
   * @param orderExistsYn      the order exists yn
   * @return the order details
   */
  Map<String, Object> getOrderDetails(Map<String, Object> paramForFacility, Long specimenId, String orderId, String languageId, String orderTypeCode, String applicationVersion, String orderExistsYn);

  /**
   * Gets order comments.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @param sectionCode   the section code
   * @return the order comments
   */
  Map<String, Object> getOrderComments(String orderId, String orderTypeCode, String sectionCode);

  /**
   * Gets actual patient id.
   *
   * @param patientId the patient id
   * @return the actual patient id
   */
  Map<String, Object> getActualPatientId(String patientId);

  /**
   * Gets filtered categories.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @param languageId  the language id
   * @return the filtered categories
   */
  List<Map<String, String>> getFilteredCategories(String facilityId, String sectionCode, String languageId);

  /**
   * Gets clinical comments.
   *
   * @param sectionCode the section code
   * @param languageId  the language id
   * @return the clinical comments
   */
  Map<String, String> getClinicalComments(String sectionCode, String languageId);


  /**
   * Gets clinical text code and description.
   *
   * @param specimenId  the specimen id
   * @param patientId   the patient id
   * @param languageId  the language id
   * @param sectionCode the section code
   * @return the clinical text code and description
   */
  List<Map<String, Object>> getOrderClinicalHistory(Long specimenId, String patientId, String languageId, String sectionCode);

  /**
   * Gets clinical text code and description.
   *
   * @param sectionCode the section code
   * @param languageId  the language id
   * @return the clinical text code and description
   */
  Map<String, List<String>> getClinicalTextCodeAndDescription(String sectionCode, String languageId);

  /**
   * Gets assign to users.
   *
   * @param facilityId         the facility id
   * @param sectionCode        the section code
   * @param applicationVersion the application version
   * @return the assign to users
   */
  List<String> getAssignToUsers(String facilityId, String sectionCode, String applicationVersion);

  /**
   * Populate order tests list.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @param sectionCode   the section code
   * @param languageId    the language id
   * @return the list
   */
  List<Map<String, Object>> populateOrderTests(String orderId, String orderTypeCode,String sectionCode,String languageId, String facilityId, String applicationVersion) throws IOException, InterruptedException;

  /**
   * Populate order tests list for acknowledgment scenarios.
   *
   * @param orderId       the order id
   * @param sectionCode   the section code
   * @param languageId    the language id
   * @param specimenNo    the specimenNo
   * @return the list
   */
  List<Map<String, Object>> populateOrderTestsAck(Long specimenNo, String sectionCode,String languageId,String orderId);

  /**
   * Gets test codes.
   *
   * @param facilityId      the facility id
   * @param sectionCode     the section code
   * @param languageId      the language id
   * @param performSiteCode the perform site code
   * @return the test codes
   */
  List<Map<String, Object>> getTestCodes(String facilityId, String sectionCode, String languageId, String performSiteCode);

  /**
   * Process dept instructions string.
   *
   * @param orderId       the order id
   * @param sectionCd     the section cd
   * @param orderLineNo   the order line no
   * @return the string
   */
  Map<String, Object> processDeptInstructions(String orderId,  String testCode, String sectionCd, int orderLineNo) ;

  /**
   * Form init map.
   *
   * @param specimenNo         the specimen no
   * @param facilityId         the facility id
   * @param languageId         the language id
   * @param applicationVersion the application version
   * @return the map
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> formInit(String specimenNo, String facilityId, String languageId, String applicationVersion, Boolean ack, String callingForm,String workStationNo) throws IOException, InterruptedException;

  /**
   * Gets location access type.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @param userId      the user id
   * @return the location access type
   */
  String getLocationAccessType(String facilityId, String sectionCode, String userId);

  /**
   * Populate from sm list item lang string.
   *
   * @param functionId       the function id
   * @param languageId       the language id
   * @param listElementValue the list element value
   * @param item             the item
   * @return the string
   */
  String populateFromSMListItemLang(String functionId, String languageId, String listElementValue, String item);

  /**
   * Hospital orders map.
   *
   * @param orderTypeCode      the order type code
   * @param facilityId         the facility id
   * @param applicationVersion the application version
   * @param sectionCode        the section code
   * @param userId             the user id
   * @param performSiteCode    the perform site code
   * @param pageable           the pageable
   * @return the map
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> hospitalOrders(String orderTypeCode, String facilityId, String applicationVersion, String sectionCode, String userId,String performSiteCode, String searchKeyword, String priorityValue,  Pageable pageable,String languageId) throws IOException, InterruptedException;

  /**
   * List of specimens map.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the map
   */
  Map<String, String> listOfSpecimens(List<String> orderId, String orderTypeCode);

  /**
   * Fetch test details map.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @param sectionCode   the section code
   * @param languageId    the language id
   * @return the map
   */
  List<Map<String, Object>> fetchTestDetails (String orderId, String orderTypeCode, String sectionCode, String languageId, String facilityId, String applicationVersion) throws IOException, InterruptedException;

  /**
   * Fetch registration details through hospital order map.
   *
   * @param specimenNo         the specimen no
   * @param orderId            the order id
   * @param languageId         the language id
   * @param orderTypeCode      the order type code
   * @param applicationVersion the application version
   * @param facilityId         the facility id
   * @param sectionCode        the section code
   * @return the map
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> fetchRegistrationDetailsThroughHospitalOrder(Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String facilityId, String sectionCode, Boolean ack, String userId, String workStationNo) throws IOException, InterruptedException;

  /**
   * Search orders map.
   *
   * @param patientId      the patient id
   * @param doctorName     the doctor name
   * @param priority       the priority
   * @param specimenNumber the specimen number
   * @param pageable       the pageable
   * @return the map
   */
  Map<String, Object> searchOrders(String patientId, String doctorName, String priority, String specimenNumber, Pageable pageable);

  /**
   * Update next specimen no.
   *
   * @param specimenNo  the specimen no
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @param flag        the flag
   */
  void updateNextSpecimenNo(String specimenNo, String facilityId, String sectionCode, boolean flag);

  /**
   * Check cancel code for suspend map.
   *
   * @return the map
   */
  Map<String, Object> checkCancelCodeForSuspend();

  /**
   * Gets source description.
   *
   * @param sourceType  the source type
   * @param sourceCode  the source code
   * @param episodeType the episode type
   * @param languageId  the language id
   * @param facilityId  the facility id
   * @return the source description
   */
  Map<String, Object> getSourceDescription(String sourceType, String sourceCode, String episodeType, String languageId, String facilityId);

  /**
   * Validate order id map.
   *
   * @param facilityId         the facility id
   * @param specimenNo         the specimen no
   * @param orderId            the order id
   * @param languageId         the language id
   * @param orderTypeCode      the order type code
   * @param applicationVersion the application version
   * @return the map
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> validateOrderId(String facilityId, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, Boolean ack, String wsNo) throws IOException, InterruptedException;
  Map<String, Object> getOrderListByEncounter(String patientId, String facilityId, String regPossBeforeCollYn, String regPossBeforeDispYn, String applicationVersion,  String orderTypeCode, Pageable pageable);
  Map<String, Object> getSpecimenGenerateYn(String facilityId, String sectionCode, String applicationVersion) throws IOException, InterruptedException;
  String checkIfAccessionExists(String specimenNo);
  Map<String, Object> getOrderTypeCode(String sectionCode);

  String getSectionInd(String sectionCode);

  List<Map<String, Object>> getListOfSpecimenResults(String facilityId, String sectionCode, String languageId);

  Map<String, Object> formInitForInvestigation(String specimenNo, String facilityId, String languageId,
		String applicationVersion, Boolean ack) throws IOException, InterruptedException;

  Map<String, Object> populateSpecimenDetailsForInvestigation(String facilityId, Long specimenNo, String languageId,
		String applicationVersion, Boolean ack) throws IOException, InterruptedException;

  Map<String, Object> getOrderDetailsForInvestigation(Map<String, Object> paramForFacility, Long specimenNo,
		String orderId, String languageId, String orderTypeCode, String applicationVersion, String orderExistsYn,
		Boolean ack);

  Map<String, Object> validateOrderIdInvestigation(String facilityId, Long specimenNo, String orderId, String languageId,
		String orderTypeCode, String applicationVersion, Boolean ack) throws IOException, InterruptedException;
  /**
   * Populate clinical history map.
   *
   * @param patientId   the patient id
   * @param specimenId  the specimen id
   * @param facilityId  the facility id
   * @param languageId  the language id
   * @param sectionCode the section code
   * @return the map
   */
  Map<String, Object> populateClinicalHistory(String patientId, Long specimenId, String facilityId, String languageId, String sectionCode);

  /**
   * Gets clinical history code and description.
   *
   * @param specimenNo the specimen no
   * @param patientId  the patient id
   * @return the clinical history code and description
   */
  List<Map<String, Object>> getClinicalHistoryCodeAndDescription (String specimenNo, String patientId);

  /**
   * Gets clinical text code desc and text.
   *
   * @param sectionCode the section code
   * @param languageId  the language id
   * @return the clinical text code desc and text
   */
	List<Map<String, String>> getClinicalTextCodeDescAndText(String sectionCode, String languageId);

	Map<String, Object> getOrderDetailsToInvestionTab(Long specimenNo, String facilityId, String orderId,
			String languageId, String orderTypeCode, String applicationVersion, Boolean ack)
			throws IOException, InterruptedException;

	String getProcessDateYn(String testCode);

	Map<String, Object> getSectionDesc(String sectionCode, String facilityId) throws IOException, InterruptedException;

	String getSpecimenLockYn(String facilityId, String sectionCode) throws IOException;

    Map<String, Object> populateSpecimenDetailsForRequest(String facilityId, Long specimenNo, String languageId, String applicationVersion) throws IOException, InterruptedException;

    String processRequestComment(String requestCommentCode1, String sectionCode, String languageId);

    ClinicalDescriptionDTO checkClinicalDescAndHandleError(String clinicalTextCode, String sectionCode, String languageId);

    String processOrder(String orderId, String testCode, String orderTestYn, String specimenNo, String patientId, String ndSectionCode, Integer orderLineNo, String orderTypeCode);

    String checkSpecimenStatus(Long specimenNo, String facilityId, String languageId);

    Map<String, Object> validateIntervalTestCode(String testCode, String orderId, String orderTypeCode,String  languageId, String numericResult, String numericPrefix, String sectionCode) throws IOException, InterruptedException;

  Map<String, Object> rlBuildOrQuestnTextRegn(String orderId, String specimenNo, String patientId,
      String sectionId, String orderTypeCode, String languageId);

  Map<String, Object> validateCommentsCode(String orderId,
      List<Map<String, Object>> orderClinicalComments, String sectionCode, String languageId);

  Map<String, Object> validateClinicalTextCode(String orderId,
      List<Map<String, Object>> orderClinicalComments, String sectionCode, String languageId);

  Map<String, Object> whenListChanged (WhenListChangedDTO request) throws IOException, InterruptedException;

  Map<String, Object> blInterfaceTestValidations(String testCode, String facilityId, String orderId,
                                                 String episodeType, String languageId, String specimenNo);

  void blInterfaceDetailsInsert(BlInterfaceDetailsDTO blInterfaceDetailsDto) throws ParseException;

  public Map<String, Object> specimenUnitLogonValidation(String specimenNo, String facilityId, String calledFromSpecimenNoOrClose, String languageId, String applicationVersion, String callingForm,String workStationNo) throws IOException, InterruptedException;
  Map<String, Object> populateSpecimenDetailsForAck(String facilityId, Long specimenNo, String languageId, String applicationVersion, String orderId) throws IOException, InterruptedException;
  Map<String, Object> whenValidateItemForClinicalText(String clinicalTextCode, String specimenNo, String facilityId, String languageId, String sectionCode) throws DataAccessException;
  Map<String, Object> getPatientClass(String orderId, String orderTypeCode, String applicationVersion, String facilityId) throws IOException, InterruptedException;
  Map<String, Object> enableDisableRequestSlip(String facilityId, String sectionCode) throws IOException, InterruptedException;
  Map<String,Object> validateNumResult(String testCode,String numericPrefix, String numericResult, String sectionCode, String languageId,Map<String,Object> response, String callingFrom) throws DataAccessException;
  void checkDuplicateCommentCodes(List<Map<String, Object>> requestCommentCode, String orderId, String sectionCode, String languageId);

  void checkCommentCodeStatus(List<Map<String, Object>> requestCommentCode, String orderId, String sectionCode, String languageId);
}
