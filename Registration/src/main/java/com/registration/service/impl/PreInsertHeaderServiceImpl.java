package com.registration.service.impl;

import com.registration.constant.Variables;
import com.registration.exception.DocumentNumberException;
import com.registration.exception.InvalidInputException;
import com.registration.model.SyAccEntityDocType;
import com.registration.repository.*;
import com.registration.service.PreInsertHeaderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation for handling pre-insert header operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PreInsertHeaderServiceImpl implements PreInsertHeaderService {

    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RlSampleTaskHdrRepository rlSampleTaskHdrRepository;
    private final PostFormsCommitServiceImpl postFormsCommitService;
    private final ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
    private final OrOrderCatalogRepository orOrderCatalogRepository;
    private final RlParamForFacilityRepository rlParamForFacilityRepository;
    private final SyAccEntityDocTypeRepository syAccEntityDocTypeRepository;
    private final SectionDetailRepository sectionDetailRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    /**
     * Generates the next task sequence number based on the given specimen number, facility ID, and sample ID.
     * PROCEDURE NAME: GEN_TASK_SEQNO
     * @param specimenNo the specimen number
     * @param facilityId the facility ID
     * @param sampleId   the sample ID
     * @return the generated task sequence number
     */
    @Override
    public Map<String, Object> genTaskSequence(String specimenNo, String facilityId, String sampleId) {
        Map<String, Object> result = new HashMap<>();
        int grpTaskSeq = 0;
        String alphaSeq = null;
        try {
            grpTaskSeq = rlSampleTaskHdrRepository.getNextGroupTaskSeqNo(specimenNo, facilityId, sampleId);
            log.info("Retrieved next group task sequence number: {} for specimenNo: {}", grpTaskSeq, specimenNo);
            if (grpTaskSeq == 0) {
                grpTaskSeq = 1;
            }
            Map<String, Object> generateAlphaSequence = postFormsCommitService.generateAlphaSequence(grpTaskSeq);
            alphaSeq = (String) generateAlphaSequence.get("vAlphaSeq");

            result.put("vGrpTaskSeq", grpTaskSeq);
            result.put("vGrpAlphaSeq", alphaSeq);
        } catch (Exception e) {
            log.error("Error generating task sequence for specimenNo: {}, facilityId: {}, sampleId: {}",
                    specimenNo, facilityId, sampleId, e);
        }
        log.info("Successfully generated task sequence: {}", result);
        return result;
    }

    /**
     * Updates the next transaction sequence number.
     * PROCEDURE NAME: UPDATE_NEXT_TRANS_SEQ
     * @param vSeqNo the current sequence number
     * @param specimenNo   the specimen number
     * @param facilityId   the facility ID
     */
    @Override
    @Transactional
    public void updateNextTransSeq(long vSeqNo, String specimenNo, String facilityId) {
        try {
            long lSeqNo = vSeqNo + 1;
            rlRequestHeaderRepository.updateNextTransSeq(specimenNo, lSeqNo, facilityId);
            log.info("Successfully updated transaction sequence for specimenNo: {} and facilityId: {} to {}",
                    specimenNo, facilityId, lSeqNo);
        } catch (DataAccessException e) {
            log.error("Failed to update transaction sequence for specimenNo: {} and facilityId: {}",
                    specimenNo, facilityId, e);
        }
    }

    /**
     * Determines whether a test is referred based on the facility ID and test code.
     * PROCEDURE NAME: REFERRED_TEST_YN
     *
     * @param facilityId The unique identifier of the facility.
     * @param testCode   The unique code of the test.
     * @return {@code "Y"} if the test is referred, otherwise {@code "N"}.
     */
    public String referredTestYn(String facilityId, String testCode) {
        try {
            List<String> referredTestYnDirect = referredTestCodeAndDescriptionRepository.getReferredTestYnDirect(facilityId, testCode);
            return referredTestYnDirect.isEmpty() ? Variables.VAR_N : Variables.VAR_Y;
        } catch (Exception e) {
            log.error("Error fetching referred test status for facilityId: {}, testCode: {}", facilityId, testCode, e);
            return Variables.VAR_N;
        }
    }

    /**
     * Fetches order catalog details based on the provided order ID and status filters.
     * PROCEDURE NAME: OPEN_ORDERCATALOGTYPE
     *
     * @param orderId      The unique identifier of the order.
     * @param orderStatus1 First order status filter.
     * @param orderStatus2 Second order status filter.
     * @param orderStatus3 Third order status filter.
     * @param vStat        Determines the sorting order of the results.
     */
    public List<Object[]> openCatalogType(String orderId, String orderStatus1, String orderStatus2,
                                String orderStatus3, String vStat) {
        boolean sortBySeqFirst = Variables.VAR_Y.equals(vStat);
        try {
            List<Object[]> orderDetails = orOrderCatalogRepository.findOrderDetails(orderId, orderStatus1, orderStatus2, orderStatus3, sortBySeqFirst);
            return orderDetails;
        } catch (Exception e) {
            log.error("Error fetching order catalog details for orderId: {}", orderId, e);
            throw new IllegalStateException("Failed to fetch order catalog details for orderId: " + orderId, e);
        }
    }

    /**
     * Implementation of SEL_UPD_DOC_NUM procedure
     * This method:
     * 1. Retrieves the document type code for the given facility
     * 2. Gets the next document number for that document type
     * 3. Updates the document type record, incrementing the next document number by 1
     *
     * Original PL/SQL procedure has a single EXCEPTION block at the end.
     *
     * @param facilityId the ID of the facility
     * @return a Map containing the document type code and document number
     * @throws DocumentNumberException if no data is found or other errors occur
     */

    @Override
    @Transactional
    public Map<String, Object> selUpdDocNum(String facilityId) {
        log.debug("Entering into selUpdDocNum() Method with facilityId: {}", facilityId);
        Map<String, Object> result = new HashMap<>();

        try {
            String docTypeCode = rlParamForFacilityRepository.findDocTypeCodeByFacilityId(facilityId);

            SyAccEntityDocType docType = syAccEntityDocTypeRepository.findByDocTypeCodeWithLock(docTypeCode);
            Long currentDocNum = docType.getNextDocNo();

            syAccEntityDocTypeRepository.updateNextDocNo(docTypeCode, currentDocNum + 1);

            result.put("docTypeCode", docTypeCode);
            result.put("docNum", currentDocNum);

            log.debug("Returning from selUpdDocNum() with result: {}", result);
            return result;

        } catch (DataAccessException e) {
            log.error("Data not found error: {}", e.getMessage());
            throw new DocumentNumberException("RD3252", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in selUpdDocNum: {}", e.getMessage(), e);
            throw new DocumentNumberException("SQLERRM", e.getMessage(), e);
        }
    }

    @Override
    public void updateSectionRequestCount(String facilityId, String sectionCode) {

        // Get the request count
        log.info("Fetching request count for facilityId={} and sectionCode={}", facilityId, sectionCode);
        Long requestCount = getRequestsCount(facilityId, sectionCode);
        log.info("Request count fetched: {}", requestCount);

        // Update the current request count in RL_SECTION_CTL
        log.info("Updating request count in RL_SECTION_CTL for facilityId={} and sectionCode={}", facilityId, sectionCode);
        rlSectionCtlRepository.updateRequestCount(facilityId, sectionCode, requestCount);
        log.info("Request count updated successfully");

    }
    public Long getRequestsCount(String facilityId, String sectionCode) {
        Long pendingRequests = sectionDetailRepository.getRequestCount(facilityId, sectionCode);
        return pendingRequests == null ? 0 : pendingRequests;
    }
}
