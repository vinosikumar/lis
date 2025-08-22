package com.acknowledge.service;

import com.acknowledge.dto.VerifyRequestDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * The interface Acknowledge service.
 */
public interface AcknowledgeService {

  /**
   * Commit form proc string.
   *
   * @param verifyRequest the verify request
   * @return the string
   */
  String commitFormProc(VerifyRequestDTO verifyRequest);

  /**
   * Gets all specimens for acknowledge and verify.
   *
   * @param facilityId      the facility id
   * @param userId          the user id
   * @param sectionCode     the section code
   * @param performSiteCode the perform site code
   * @param languageId      the language id
   * @param pageable        the pageable
   * @return the all specimens for acknowledge and verify
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> getAllSpecimensForAcknowledgeAndVerify(String facilityId, String userId, String sectionCode, String performSiteCode, String languageId, Pageable pageable) throws IOException, InterruptedException;

  /**
   * Gets specimen details for ack and verify.
   *
   * @param specimenNumber  the specimen number
   * @param facilityId      the facility id
   * @param languageId      the language id
   * @param performSiteCode the perform site code
   * @return the specimen details for ack and verify
   * @throws IOException          the io exception
   * @throws InterruptedException the interrupted exception
   */
  Map<String, Object> getSpecimenDetailsForAckAndVerify(String specimenNumber, String sectionCode, String facilityId,
                                                        String languageId, String performSiteCode,
                                                         String userId, String workStationNumber) throws IOException, InterruptedException ;


  /**
   * Gets requests count.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @return the requests count
   */
  Long getRequestsCount(String facilityId, String sectionCode);

  /**
   * Update section request count.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   */
  void updateSectionRequestCount(String facilityId, String sectionCode);

  /**
   * Insert analyzer request.
   *
   * @param facilityId  the facility id
   * @param specimenNo  the specimen no
   * @param sectionCode the section code
   * @param wsNo        the ws no
   */
  void insertAnalyzerRequest(String facilityId, String specimenNo, String sectionCode, String wsNo);

  /**
   * Check order status code string.
   *
   * @param statusType the status type
   * @return the string
   */
  String checkOrderStatusCode(String statusType);

  /**
   * Update order line parent child.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @param contOrderInd  the cont order ind
   * @param parentOrderId the parent order id
   * @param cancelReason  the cancel reason
   * @param userId        the user id
   */
  void updateOrderLineParentChild(String orderId, String orderTypeCode, String contOrderInd, String parentOrderId, String cancelReason, String userId);

  /**
   * Update order status req.
   *
   * @param orderId           the order id
   * @param orderTypeCode     the order type code
   * @param mordStatus        the mord status
   * @param orderStatusType   the order status type
   * @param specCollnDateTime the spec colln date time
   * @param userId            the user id
   * @param cancelReason      the cancel reason
   */
  void updateOrderStatusReq(String orderId, String orderTypeCode, String mordStatus, String orderStatusType, LocalDateTime specCollnDateTime, String userId,String cancelReason);

  /**
   * Update dependents.
   *
   * @param specimenNo           the specimen no
   * @param patientId            the patient id
   * @param facilityId           the facility id
   * @param sectionCode          the section code
   * @param languageId           the language id
   * @param userId               the user id
   * @param specimenRegdDateTime the specimen regd date time
   * @param orderId              the order id
   * @param orderTypeCode        the order type code
   */
  void updateDependents(String specimenNo, String patientId, String facilityId, String sectionCode, String languageId, String userId, LocalDateTime specimenRegdDateTime, String orderId, String orderTypeCode, boolean smInstallationTabCheck, String workStationNumber) ;

  /**
   * Process order status.
   *
   * @param oldRequestCheck        the old request check
   * @param requestCheck           the request check
   * @param facilityId             the facility id
   * @param sectionCode            the section code
   * @param specimenNo             the specimen no
   * @param orderId                the order id
   * @param orderTypeCode          the order type code
   * @param specCollnDateTime      the spec colln date time
   * @param userId                 the user id
   * @param categoryCode           the category code
   * @param categoryYear           the category year
   * @param categoryNumber         the category number
   * @param smInstallationTabCheck the sm installation tab check
   * @param ndHmcYn                the nd hmc yn
   * @param patientId              the patient id
   * @param languageId             the language id
   * @param specimenRegdDateTime   the specimen regd date time
   * @param wsNo                   the ws no
   * @param cancelReason           the cancel Reason
   */
  void processOrderStatus(String oldRequestCheck, String requestCheck, String facilityId, String sectionCode, String specimenNo, String orderId, String orderTypeCode, LocalDateTime specCollnDateTime, String userId, String categoryCode, String categoryYear, String categoryNumber, boolean smInstallationTabCheck, String ndHmcYn, String patientId , String languageId, LocalDateTime specimenRegdDateTime, String wsNo , String cancelReason);

    Map<String, String> getCategoryYear(String categoryCode, String sectionCode, String languageId, String facilityId);

  Map<String, Object> whenValidateCategoryYear(String categoryYear, String categoryCode, String categoryNumber, String languageId) throws DataAccessException;

  Map<String, Object> whenValidateCategoryNumber(String facilityId, String sectionCode, String categoryNumber, String categoryCode, String categoryYear, String languageId) throws DataAccessException;

  Map<String, Object> whenNewRecordInstance(String sectionCode, String facilityId, String languageId, String userId) throws DataAccessException;

  Map<String, Object> whenValidateItemForAssignTo(String assignTo, String specimenNo, String sectionCode, String facilityId, String languageId, String applicationVersion) throws DataAccessException;

  Map<String, Object> whenListChanged(String sectionCode, String languageId, String userId, String facilityId, String performSiteCode) throws IOException, InterruptedException;

  void whenValidateItem(String sectionCode, String facilityId, String user, String languageId) throws DataAccessException;

  Map<String, Object> getLocAccessType(String sectionCode, String facilityId, String user);

	Map<String, Object> getAllSpecimensForAcknowledgeAndVerifyBySpecimen(String facilityId, String userId,
			String performSiteCode, String languageId, String specimenNo) throws IOException, InterruptedException;

  void categoryNumberValidation(VerifyRequestDTO verifyRequestDTO);
}
