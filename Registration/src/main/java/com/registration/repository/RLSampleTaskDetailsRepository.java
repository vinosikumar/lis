package com.registration.repository;

import com.registration.model.RLSampleTaskDetails;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RLSampleTaskDetailsRepository extends JpaRepository<RLSampleTaskDetails, String> {

    @Modifying
    @Query(value = "INSERT INTO RL_SAMPLE_TASK_DETAILS " +
            "(OPERATING_FACILITY_ID, SPECIMEN_NO, SECTION_CODE, SAMPLE_ID, " +
            "GROUP_TASK_CODE, TRANS_SEQ_NO, TASK_INDICATOR, AFFECTED_IND, " +
            "ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, " +
            "MODIFIED_FACILITY_ID, ADDED_BY_ID, ADDED_DATE, MODIFIED_BY_ID, " +
            "MODIFIED_DATE, CANCELLED_YN, CANCELLED_BY, CANCEL_DATE_TIME, " +
            "CANCEL_CODE, SLIDE_FOR_TRANS_SEQ_NO) " +
            "VALUES (:facilityId, :specimenNo, :sectionCode, :sampleId, " +
            ":taskCode, :transSeqNo, :taskIndicator, :affectedInd, :wsNo, " +
            ":facilityId, :wsNo, :facilityId, :userId, SYSDATE, :userId, " +
            "SYSDATE, :cancelledYn, :cancelledBy, :cancelDateTime, " +
            ":cancelCode, :slideForTransSeqNo)", nativeQuery = true)
    void insertSampleTaskDetail(@Param("facilityId") String facilityId,
                                @Param("specimenNo") Long specimenNo,
                                @Param("sectionCode") String sectionCode,
                                @Param("sampleId") String sampleId,
                                @Param("taskCode") String taskCode,
                                @Param("transSeqNo") Long transSeqNo,
                                @Param("taskIndicator") String taskIndicator,
                                @Param("affectedInd") String affectedInd,
                                @Param("wsNo") String wsNo,
                                @Param("userId") String userId,
                                @Param("cancelledYn") String cancelledYn,
                                @Param("cancelledBy") String cancelledBy,
                                @Param("cancelDateTime") String cancelDateTime,
                                @Param("cancelCode") String cancelCode,
                                @Param("slideForTransSeqNo") String slideForTransSeqNo);
}
