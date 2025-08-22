package com.registration.repository;

import com.registration.model.RLBlocksForSample;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RLBlocksForSampleRepository extends JpaRepository<RLBlocksForSample, String> {

    @Modifying
    @Query(value = "INSERT INTO RL_BLOCKS_FOR_SAMPLE(" +
            "OPERATING_FACILITY_ID, SPECIMEN_NO, SAMPLE_ID, BLOCK_SEQ_NO, " +
            "ALPHA_BLOCK_SEQ_NO, NO_OF_TISSUES, REGROSSING_YN, BLOCK_CONSUMED_YN, " +
            "BLOCK_DESCRIPTION, REGROSS_ID, BLOCK_INDICATOR, ADDED_BY_ID, " +
            "ADDED_DATE, MODIFIED_BY_ID, MODIFIED_DATE, ADDED_AT_WS_NO, " +
            "ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
            "VALUES (:facilityId, :specimenNo, :sampleId, :blockSeqNo, " +
            ":alphaBlockSeqNo, :noOfTissues, :regrossingYn, :blockConsumedYn, " +
            ":blockDescription, :regrossId, :blockIndicator, :userId, " +
            "SYSDATE, :userId, SYSDATE, :wsNo, :facilityId, :wsNo, :facilityId)",
            nativeQuery = true)
    void insertBlockForSample(@Param("facilityId") String facilityId,
                              @Param("specimenNo") Long specimenNo,
                              @Param("sampleId") String sampleId,
                              @Param("blockSeqNo") Long blockSeqNo,
                              @Param("alphaBlockSeqNo") String alphaBlockSeqNo,
                              @Param("noOfTissues") Long noOfTissues,
                              @Param("regrossingYn") String regrossingYn,
                              @Param("blockConsumedYn") String blockConsumedYn,
                              @Param("blockDescription") String blockDescription,
                              @Param("regrossId") String regrossId,
                              @Param("blockIndicator") String blockIndicator,
                              @Param("userId") String userId,
                              @Param("wsNo") String wsNo);
}
