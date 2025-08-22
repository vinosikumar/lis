package com.result.repository;

import com.result.model.RLNotifyDetails;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RlNotifyDetailsRepository extends JpaRepository<RLNotifyDetails, Long> {
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO RL_NOTIFY_DETAILS (
            OPERATING_FACILITY_ID,
            SPECIMEN_NO,
            PATIENT_ID,
            NOTIFY_CODE,
            NOTIFY_TEXT,
            NOTIFY_BY,
            NOTIFY_TO,
            NOTIFY_DATE_TIME,
            ADDED_BY_ID,
            ADDED_DATE,
            ADDED_AT_WS_NO,
            ADDED_FACILITY_ID,
            MODIFIED_BY_ID,
            MODIFIED_DATE,
            MODIFIED_AT_WS_NO,
            MODIFIED_FACILITY_ID
        ) VALUES (
            :facilityId,
            :specimenNo,
            :patientId,
            :notifyCode,
            :notifyText,
            :notifyBy,
            :notifyTo,
            :notifyDateTime,
            :addedById,
            CURRENT_TIMESTAMP,
            :addedAtWsNo,
            :addedFacilityId,
            :addedById,
            CURRENT_TIMESTAMP,
            :addedAtWsNo,
            :addedFacilityId
        )
        """, nativeQuery = true)
    void insertNotifyDetail(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("patientId") String patientId,
            @Param("notifyCode") String notifyCode,
            @Param("notifyText") String notifyText,
            @Param("notifyBy") String notifyBy,
            @Param("notifyTo") String notifyTo,
            @Param("notifyDateTime") LocalDateTime notifyDateTime,
            @Param("addedById") String addedById,
            @Param("addedAtWsNo") String addedAtWsNo,
            @Param("addedFacilityId") String addedFacilityId
    );

    @Query(value = "SELECT * FROM RL_NOTIFY_DETAILS WHERE SPECIMEN_NO = :specimenNo ORDER BY NOTIFY_DATE_TIME", nativeQuery = true)
    List<RLNotifyDetails> findBySpecimenNoOrdered(@Param("specimenNo") String specimenNo);

    @Modifying
    @Transactional
    @Query(value = """
    UPDATE RL_NOTIFY_DETAILS SET
        PATIENT_ID = :patientId,
        NOTIFY_CODE = :notifyCode,
        NOTIFY_TEXT = :notifyText,
        NOTIFY_BY = :notifyBy,
        NOTIFY_TO = :notifyTo,
        NOTIFY_DATE_TIME = :notifyDateTime,
        MODIFIED_BY_ID = :modifiedById,
        MODIFIED_DATE = CURRENT_TIMESTAMP,
        MODIFIED_AT_WS_NO = :wsNo,
        MODIFIED_FACILITY_ID = :facilityId
    WHERE SPECIMEN_NO = :specimenNo AND
          NOTIFY_BY = :oldNotifyBy AND
          NOTIFY_TO = :oldNotifyTo AND
          NOTIFY_CODE = :oldNotifyCode AND
          NOTIFY_TEXT = :oldNotifyText
    """, nativeQuery = true)
    void updateNotifyDetailByMatch(
            @Param("patientId") String patientId,
            @Param("notifyCode") String notifyCode,
            @Param("notifyText") String notifyText,
            @Param("notifyBy") String notifyBy,
            @Param("notifyTo") String notifyTo,
            @Param("notifyDateTime") LocalDateTime notifyDateTime,
            @Param("modifiedById") String modifiedById,
            @Param("wsNo") String wsNo,
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("oldNotifyBy") String oldNotifyBy,
            @Param("oldNotifyTo") String oldNotifyTo,
            @Param("oldNotifyCode") String oldNotifyCode,
            @Param("oldNotifyText") String oldNotifyText
    );

    @Query(value = """
    SELECT SHORT_DESC 
    FROM RL_RESULT_NOTIFY_CODE 
    WHERE SECTION_CODE = :sectionCode 
      AND RESULT_NOTIFY_CODE = :notifyCode
    """, nativeQuery = true)
    String findShortDescBySectionCodeAndNotifyCode(@Param("sectionCode") String sectionCode,
                                                   @Param("notifyCode") String notifyCode);

}
