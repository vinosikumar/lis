package com.result.repository;

import com.result.model.RlResultModifyReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface RlResultModifyReasonRepository extends JpaRepository<RlResultModifyReason, Long> {

    long countBySpecimenNoAndTestCodeAndModifyLogSeqNo(Long specimenNo, String testCode, Long modifyLogSeqNo);

     @Query(value = "SELECT COUNT(*) FROM RL_RESULT_MODIFY_REASON  WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId AND TEST_CODE = :testCode AND MODIFY_LOG_SEQ_NO = :modifySeqNo", nativeQuery = true)
    int countBySpecimenNoAndFacilityIdAndTestCodeAndModifySeqNo(
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode,
            @Param("modifySeqNo") Long modifySeqNo
    );

    @Modifying
    @Query(value = "INSERT INTO RL_RESULT_MODIFY_REASON " +
            "(OPERATING_FACILITY_ID,SPECIMEN_NO, PATIENT_ID, GROUP_TEST_CODE, TEST_CODE, REMARK_CODE, REMARK_TEXT, " +
            "RELEASED_BY, RELEASED_DATE, MODIFY_LOG_SEQ_NO, MODIFY_COMPONENTS_IND, " +
            "NUMERIC_PREFIX, NUMERIC_RESULT, ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, " +
            "ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
            "VALUES (:facilityId, :specimenNo, :patientId, :groupTestCode, :testCode, :remarkCode, :remarkText, " +
            ":releasedBy, :releasedDate, :modifySeqNo, :modifyInd, :numericPrefix, :numericResult, " +
            ":userId, :userId, SYSTIMESTAMP, SYSTIMESTAMP, :wsNo, :facilityId, :wsNo, :facilityId)",
            nativeQuery = true)
    void insertResultModifyReason(
            @Param("specimenNo") Long specimenNo,
            @Param("patientId") String patientId,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode,
            @Param("remarkCode") String remarkCode,
            @Param("remarkText") String remarkText,
            @Param("releasedBy") String releasedBy,
            @Param("releasedDate") LocalDateTime releasedDate,
            @Param("numericPrefix") String numericPrefix,
            @Param("numericResult") String numericResult,
            @Param("modifyInd") String modifyInd,
            @Param("facilityId") String facilityId,
            @Param("wsNo") String wsNo,
            @Param("modifySeqNo") Long modifySeqNo,
            @Param("userId") String userId
    );
    
	@Query(value = "SELECT COUNT(*) FROM RL_RESULT_MODIFY_REASON  WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	int countBySpecimenNoAndFacilityId(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

    @Query("SELECT COUNT(r) FROM RlResultModifyReason r WHERE r.specimenNo = :pSpecimenNo AND r.operatingFacilityId = :facilityId")
    int getModifyIndicatorCount(@Param("pSpecimenNo") Long pSpecimenNo, @Param("facilityId") String facilityId);

    @Query(value = " SELECT RL_MODIFY_LOG_SEQUENCE_NO.NEXTVAL " +
                   " FROM DUAL ", nativeQuery = true)
    Long getSequenceNumber();
}
