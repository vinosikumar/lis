package com.registration.repository;

import com.registration.dto.SampleDetailsDTO;
import com.registration.model.RLSampleDetails;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface RLSampleDetailsRepository extends JpaRepository<RLSampleDetails, String> {

    @Modifying
    @Query(value = "INSERT INTO RL_SAMPLE_DETAILS(" +
            "OPERATING_FACILITY_ID, SPECIMEN_NO, SAMPLE_ID, SECTION_CODE, " +
            "TEST_CODE, SEQ_NO, TISSUE_DESC_CODE, ANATOMY_SITE_CODE, " +
            "FIXATIVE_CODE, ADEQUACY_CODE, URGENCY_INDICATOR, TECHNICIAN_ID, " +
            "CANCELLED_YN, CANCEL_CODE, DISCONTINUE_YN, SAMPLE_CONSUMED_YN, " +
            "GROSSING_YN, SAMPLE_RECEIVED_BY, SAMPLE_COLL_DATE_TIME, " +
            "SAMPLE_PREPARED_BY, ASSIGN_TO, BLOCK_EXIST_YN, SAMPLE_INDICATOR, " +
            "REGROSSING_COUNTER, ADDED_BY_ID, ADDED_DATE, MODIFIED_BY_ID, " +
            "MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, " +
            "MODIFIED_FACILITY_ID, STATUS, NO_OF_BLOCKS_RECEIVED, DUMMY_SAMPLE_YN) " +
            "VALUES (:facilityId, :specimenNo, :sampleId, :sectionCode, " +
            ":testCode, :seqNo, :tissueDesc, :anatomyCode, :fixativeCode, " +
            ":adequacyCode, :urgencyIndicator, :technicianId, " +
            ":cancelledYn, :cancelCode, :discontinueYn, :sampleConsumedYn, " +
            ":grossingYn, :userId, SYSDATE, " +
            ":userId, :assignTo, :blockExistYn, :sampleIndicator, " +
            ":regrossingCounter, :userId, SYSDATE, :userId, " +
            "SYSDATE, :wsNo, :facilityId, :wsNo, :facilityId, " +
            ":status, :noOfBlocks, :dummySampleYn)", nativeQuery = true)
    void insertSampleDetails(@Param("facilityId") String facilityId,
                             @Param("specimenNo") Long specimenNo,
                             @Param("sampleId") String sampleId,
                             @Param("sectionCode") String sectionCode,
                             @Param("testCode") String testCode,
                             @Param("seqNo") Long seqNo,
                             @Param("tissueDesc") String tissueDesc,
                             @Param("anatomyCode") String anatomyCode,
                             @Param("fixativeCode") String fixativeCode,
                             @Param("adequacyCode") String adequacyCode,
                             @Param("urgencyIndicator") String urgencyIndicator,
                             @Param("technicianId") String technicianId,
                             @Param("cancelledYn") String cancelledYn,
                             @Param("cancelCode") String cancelCode,
                             @Param("discontinueYn") String discontinueYn,
                             @Param("sampleConsumedYn") String sampleConsumedYn,
                             @Param("grossingYn") String grossingYn,
                             @Param("assignTo") String assignTo,
                             @Param("blockExistYn") String blockExistYn,
                             @Param("sampleIndicator") String sampleIndicator,
                             @Param("regrossingCounter") Long regrossingCounter,
                             @Param("userId") String userId,
                             @Param("wsNo") String wsNo,
                             @Param("status") String status,
                             @Param("noOfBlocks") Long noOfBlocks,
                             @Param("dummySampleYn") String dummySampleYn);

    @Query(value = "SELECT COUNT(1) FROM RL_PATIENT_CLINICAL_TEXT " +
            "WHERE specimen_no = :specimenNo " + "AND operating_facility_id = :facilityId " +
           "AND clinical_text_code = '1'",
            nativeQuery = true)
    int checkQuestionnaireExist(@Param("specimenNo") String specimenNo,
                                @Param("facilityId") String facilityId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO RL_SAMPLE_DETAILS 
        (OPERATING_FACILITY_ID, SPECIMEN_NO, SAMPLE_ID, SECTION_CODE, TEST_CODE, 
         SEQ_NO, BLOCK_EXIST_YN, SAMPLE_INDICATOR, ADDED_BY_ID, ADDED_DATE, 
         MODIFIED_BY_ID, MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, 
         MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, DUMMY_SAMPLE_YN) 
        VALUES 
        (:facilityId, :specimenNo, :sampleId, :sectionCode, NULL, 
         1, 'N', 'NA', :user, CURRENT_TIMESTAMP, 
         :user, CURRENT_TIMESTAMP, :wsNo, :facilityId, 
         :wsNo, :facilityId, 'Y')
        """, nativeQuery = true)
	void insertSampleDetail(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") Long specimenNo,
            @Param("sampleId") String sampleId,
            @Param("sectionCode") String sectionCode,
            @Param("user") String userId,
            @Param("wsNo") String wsNo
    );

}

