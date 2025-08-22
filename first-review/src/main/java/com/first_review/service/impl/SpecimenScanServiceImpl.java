package com.first_review.service.impl;

import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.repository.RlRequestDetailRepository;
import com.emlis.common.repository.RlRequestDetailRepository;
import com.first_review.constant.FirstReviewVariables;
import com.first_review.dto.SpecimenDetailDTO;
import com.first_review.service.SpecimenScanService;
import com.first_review.exception.BusinessException;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import com.emlis.common.repository.*;
import com.first_review.constant.FirstReviewVariables;
import com.first_review.exception.BusinessException;
import com.first_review.exception.ErrorCodes;
import com.first_review.repository.SampleDetailsRepository;
import com.first_review.service.SpecimenScanService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SpecimenScanServiceImpl implements SpecimenScanService {

    private final RlTestResultRepository rlTestResultRepository;
    private final UserDeptViewResultsRepository UserDeptViewResultsRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private final RlPatientMarkersRepository rlPatientMarkersRepository;
    private final SampleDetailsRepository sampleDetailsRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    /**
     * procedure GET_ORDER_DETAILS
     * Retrieves order details based on the provided OrderDetailsDTO.
     *
     * This method fetches the order status from the repository and determines whether the order exists or not.
     *
     * @param orderDetailDTO The DTO containing order-related information such as orderId and orderTypeCode.
     * @return OrderDetailsDTO populated with the order status and existence status.
     * @throws IOException If there's an error during I/O operations
     * @throws InterruptedException If the operation is interrupted
     * @throws DataAccessException If there's an error accessing the database
     */
    @Override
    public OrderDetailsDTO getOrderDetails(SpecimenDetailDTO orderDetailDTO) throws IOException, InterruptedException, DataAccessException {
        log.debug("Fetching order details for OrderId: {}, OrderTypeCode: {}", orderDetailDTO.getOrderId(), orderDetailDTO.getOrderTypeCode());
        OrderDetailsDTO orderDTO = new OrderDetailsDTO();
        String orderStatus = orderHistoryRepository.findOrderStatus(orderDetailDTO.getOrderId(),
                orderDetailDTO.getOrderTypeCode());
        if (orderStatus != null) {
            orderDTO.setOrderStatus(orderStatus);
            orderDTO.setOrderExistsYn(FirstReviewVariables.YES_FLAG);
        } else {
            orderDTO.setOrderExistsYn(FirstReviewVariables.NO_FLAG);
        }
        log.info("Order details retrieved successfully. Order exists: {}", orderDTO.getOrderExistsYn());
        return orderDTO;
    }


    /**
     * procedure: check_confidential_access_1
     * Check if confidential access is allowed
     * @param specimenNo
     * @param facilityId
     * @param userId
     * @param languageId
     */

    private void checkConfidentialAccess(Long specimenNo, String facilityId, String userId, String languageId)throws DataAccessException {
        List<Object[]> testCodeAndSectionCode = rlTestResultRepository
                .findTestCodeAndSectionCodeBySpecimenAndFacility(specimenNo, facilityId);

        String confidentialYn = FirstReviewVariables.NO_FLAG; // l_confidential_yn variable in procedure
        String pSectionCode = null; // this p_section variable used in procedure

        for (Object[] testCodeAndSection : testCodeAndSectionCode) {
            String testCode = null;
            if (testCodeAndSection != null && testCodeAndSection.length > 0 && testCodeAndSection[0] != null) {
                testCode = testCodeAndSection[0].toString();
            }
            String sectionCode = null;
            if (testCodeAndSection != null && testCodeAndSection.length > 1 && testCodeAndSection[1] != null) {
                sectionCode = testCodeAndSection[1].toString();
            }
            confidentialYn = rlTestResultRepository.findConfidentialYnByTestCodeAndSectionCode(testCode, sectionCode);
            if (FirstReviewVariables.YES_FLAG.equals(confidentialYn)) {
                pSectionCode = sectionCode;
                break;
            }
        }

        if (FirstReviewVariables.YES_FLAG.equals(confidentialYn)) {
            Optional<String> lViewConfResult = UserDeptViewResultsRepository
                    .findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(pSectionCode, facilityId, userId);
            if (lViewConfResult.isEmpty()) {

                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                        ErrorCodes.ERROR_RL7797 + "- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, languageId));
            }
        }
    }

    /**
     * Procedure CHECK_INTERVAL_SPECIMEN
     * Checks if a specimen is part of an interval test based on its specimen number and facility ID.
     * If the specimen is part of an interval test, the method returns "Y". If not, it returns "N".
     * In case of an error while querying the database, the method returns "N".
     *
     * @param specimenNo The specimen number to check.
     * @param facilityId The facility ID where the specimen exists.
     * @return The status indicating if the specimen is part of an interval test: "Y" if it is, "N" if not.
     * @throws RuntimeException If there is an issue with database retrieval or other error, the status will be "N".
     */
    public String checkIntervalSpecimen(String specimenNo, String facilityId) {
        String ndIntervalTestYn = "N";
        try {
            Long count = rlIntervalTestSpecimensRepository.countIntervalSpecimens(specimenNo, facilityId);
            if (count != null && count > 0) {
                ndIntervalTestYn = "Y";
            }
        } catch (Exception e) {
            log.error("Error checking interval specimen", e);
            ndIntervalTestYn = "N";
        }
        return ndIntervalTestYn;
    }

    /**
     * Checks if patient markers exist for a patient. Implementation of PL/SQL
     * procedure CHECK_PATIENT_MARKERS_EXIST.
     *
     * @param patientId Patient ID
     * @return 'Y' if markers exist, 'N' if not or in case of error
     * @throws DataAccessException if the operation is interrupted
     */
    @Override
    public String checkPatientMarkersExist(String patientId) throws DataAccessException {
        // Count records from RL_PATIENT_MARKERS for the patient
        long count = rlPatientMarkersRepository.countByPatientId(patientId);

        // Return 'Y' if count > 0, otherwise 'N'
        return (count > 0) ? FirstReviewVariables.YES_FLAG : FirstReviewVariables.NO_FLAG;
    }

    /**
     * Procedure name : CHECK_SAMPLE_EXIST
     * checks if patient has sample or not  based
     * @Param specimenNo specimen_no
     * @Param operatingFacilityId  operating_facility_id
     * return boolean value
     * @throws DataAccessException if the operation is interrupted
     */

    public boolean checkSampleExist(Long specimenNo,String operatingFacilityId) throws DataAccessException {
        return sampleDetailsRepository.existsValidSample(specimenNo, operatingFacilityId);
    }

    /**
     * Procedure CHECK_SPECIMEN_LOCK
     * Checks whether a specimen is locked by attempting to find and lock it using the "NOWAIT" method.
     * If the specimen is successfully locked, it returns "N" (not locked). Otherwise, the status will remain "N".
     * If an exception occurs during the process, the status is set to "L".
     *
     * @param facilityId The facility ID where the specimen exists.
     * @param specimenNo The specimen number to check for locking status.
     * @return The status of the specimen lock: "N" if the specimen is not locked, "L" if there is a lock failure.
     * @throws RuntimeException If an error occurs while interacting with the database, the status will be "L".
     */
    @Override
    @Transactional
    public String checkSpecimenLock(String facilityId, String specimenNo) {
        String status = "N";
        try{
            List<String> results = rlTestResultRepository.findAndLockWithNowait(specimenNo, facilityId);
        }catch(Exception e){
            log.info("Error checking specimen lock: {}", e.getMessage());
            status = "L";
        }
        return status;
    }
}
