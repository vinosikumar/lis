package com.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.order.model.ClinicalTextCode;
import com.order.model.compositekeys.ClinicalTextCodeId;

import jakarta.transaction.Transactional;


@Repository
public interface ClinicalTextCodeRepository extends JpaRepository<ClinicalTextCode, ClinicalTextCodeId> {

    @Query("SELECT COUNT(c) FROM ClinicalTextCode c WHERE c.id.sectionCode = :sectionCode AND c.id.clinicalTextCode = :clinicalTextCode")
    int countBySectionCodeAndClinicalTextCode(@Param("sectionCode") String sectionCode, @Param("clinicalTextCode") String clinicalTextCode);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_CLINICAL_TEXT_CODE " +
            "(SECTION_CODE, CLINICAL_TEXT_CODE, SHORT_DESC, LONG_DESC, CLINICAL_TEXT, " +
            "ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO, " +
            "ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
            "VALUES (:sectionCode, :clinicalTextCode, :shortDesc, :longDesc, :clinicalText, " +
            ":user, :user, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, " +
            ":addedAtWsNo, :addedFacilityId, :modifiedAtWsNo, :modifiedFacilityId)",
            nativeQuery = true)
    void insertClinicalTextCode(@Param("sectionCode") String sectionCode,
                                @Param("clinicalTextCode") String clinicalTextCode,
                                @Param("shortDesc") String shortDesc,
                                @Param("longDesc") String longDesc,
                                @Param("clinicalText") String clinicalText,
                                @Param("user") String user,
                                @Param("addedAtWsNo") String addedAtWsNo,
                                @Param("addedFacilityId") String addedFacilityId,
                                @Param("modifiedAtWsNo") String modifiedAtWsNo,
                                @Param("modifiedFacilityId") String modifiedFacilityId);

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO RL_PATIENT_CLINICAL_TEXT (
                OPERATING_FACILITY_ID, SPECIMEN_NO, PATIENT_ID, CLINICAL_TEXT_CODE, CLINICAL_TEXT,
                SERIAL_NO, ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO,
                ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, ORDER_QUESTIONNAIRE_YN
            )
            VALUES (
                :facilityId, :specimenNo, :patientId, :clinicalTextCode,
                :clinicalText,
                :serialNo, :user, :user, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
                :wsNo, :facilityId, :wsNo, :facilityId, 'Y'
            )
            """, nativeQuery = true)
    void insertClinicalTextRecord(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("patientId") String patientId,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("clinicalText") String clinicalText,
            @Param("serialNo") int serialNo,
            @Param("user") String user,
            @Param("wsNo") String wsNo
    );

    @Modifying
    @Query(value = """
    UPDATE RL_PATIENT_CLINICAL_TEXT
    SET CLINICAL_TEXT = CLINICAL_TEXT || chr(10) || :clinicalText,
    MODIFIED_DATE = SYSDATE,
    MODIFIED_BY_ID = :user,
    MODIFIED_AT_WS_NO = :wsNo
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId
    AND CLINICAL_TEXT_CODE = :clinicalTextCode
    """, nativeQuery = true)
    void updateClinicalText(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("clinicalTextCode") int clinicalTextCode,
            @Param("clinicalText") String clinicalText,
            @Param("user") String user,
            @Param("wsNo") String wsNo
    );

    @Modifying
    @Transactional
    @Query(value = """
    INSERT INTO RL_CLINICAL_TEXT_CODE (
        SECTION_CODE, CLINICAL_TEXT_CODE, SHORT_DESC, LONG_DESC, CLINICAL_TEXT,
        ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE,
        ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID
    )
    VALUES (
        :sectionCode, :clinicalTextCode, :shortDesc, :longDesc, :longDesc,
        :user, :user, SYSDATE, SYSDATE,
        :wsNo, :facilityId, :wsNo, :facilityId
    )
    """, nativeQuery = true)
    void insertIfNotExists(
            @Param("sectionCode") String sectionCode,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("shortDesc") String shortDesc,
            @Param("longDesc") String longDesc,
            @Param("user") String user,
            @Param("wsNo") String wsNo,
            @Param("facilityId") String facilityId
    );


    @Modifying
    @Transactional
    @Query(value = """
    INSERT INTO RL_PATIENT_CLINICAL_TEXT (
        OPERATING_FACILITY_ID, SPECIMEN_NO, PATIENT_ID, CLINICAL_TEXT_CODE, CLINICAL_TEXT, 
        SERIAL_NO, ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, 
        ADDED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, ORDER_QUESTIONNAIRE_YN
    ) VALUES (
        :facilityId, :specimenNo, :patientId, :clinicalTextCode, 
        :testDesc || :testHead || :itemComments || CHR(10) || :orderLineLabelText || :labelTextHead || :orderLineFieldValue, 
        :serialNo, :user, :user, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 
        :wsNo, :facilityId, :wsNo, :facilityId, 'Y'
    )
""", nativeQuery = true)

    void insertPatientClinicalText(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("patientId") String patientId,
            @Param("clinicalTextCode") int clinicalTextCode,
            @Param("testDesc") String testDesc,
            @Param("testHead") String testHead,
            @Param("itemComments") String itemComments,
            @Param("orderLineLabelText") String orderLineLabelText,
            @Param("labelTextHead") String labelTextHead,
            @Param("orderLineFieldValue") String orderLineFieldValue,
            @Param("serialNo") String serialNo,
            @Param("user") String user,
            @Param("wsNo") String wsNo
    );

    @Query(value = """
                SELECT COUNT(1)
                FROM RL_CLINICAL_TEXT_CODE 
                WHERE SECTION_CODE = :sectionCode 
                AND CLINICAL_TEXT_CODE = :clinicalTextCode
            """, nativeQuery = true)
    int countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
            @Param("sectionCode") String sectionCode,
            @Param("clinicalTextCode") String clinicalTextCode
    );

    @Modifying
    @Transactional
    @Query(value = """
                UPDATE RL_PATIENT_CLINICAL_TEXT
                SET CLINICAL_TEXT = CLINICAL_TEXT || chr(10) || :labelTextChng || :testDesc || :testHead || :itemComments || 
                                    :orderLineLabelText || :labelTextHead || :orderLineFieldValue,
                MODIFIED_DATE = SYSDATE,
                MODIFIED_BY_ID = :user,
                MODIFIED_AT_WS_NO = :wsNo
                WHERE SPECIMEN_NO = :specimenNo
                AND OPERATING_FACILITY_ID = :facilityId
                AND CLINICAL_TEXT_CODE = :clinicalTextCode
            """, nativeQuery = true)
    void updateClinicalText(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("labelTextChng") String labelTextChng,
            @Param("testDesc") String testDesc,
            @Param("testHead") String testHead,
            @Param("itemComments") String itemComments,
            @Param("orderLineLabelText") String orderLineLabelText,
            @Param("labelTextHead") String labelTextHead,
            @Param("orderLineFieldValue") String orderLineFieldValue,
            @Param("user") String user,
            @Param("wsNo") String wsNo
    );

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO RL_PATIENT_CLINICAL_TEXT (
            OPERATING_FACILITY_ID, SPECIMEN_NO, PATIENT_ID, CLINICAL_TEXT_CODE, CLINICAL_TEXT, SERIAL_NO,
            ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID,
            MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, ORDER_QUESTIONNAIRE_YN
        ) VALUES (
            :facilityId, :specimenNo, :patientId, :clinicalTextCode, 
            (:testDesc || :testHead || :itemComments || CHR(10)), 
            :serialNo, :user, :user, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 
            :wsNo, :facilityId, :wsNo, :facilityId, 'Y'
        )
        """, nativeQuery = true)
    void savePatientClinicalText(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("patientId") String patientId,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("testDesc") String testDesc,
            @Param("testHead") String testHead,
            @Param("itemComments") String itemComments,
            @Param("serialNo") String serialNo,
            @Param("user") String user,
            @Param("wsNo") String wsNo
    );

    @Modifying
    @Transactional
    @Query(value = "UPDATE RL_PATIENT_CLINICAL_TEXT " +
            "SET CLINICAL_TEXT = CLINICAL_TEXT || CHR(10) || :labelTextChng || :testDesc || :testHead || :itemComments " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND CLINICAL_TEXT_CODE = :clinicalTextCode",
            nativeQuery = true)
    void appendClinicalText(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("labelTextChng") String labelTextChng,
            @Param("testDesc") String testDesc,
            @Param("testHead") String testHead,
            @Param("itemComments") String lItemComments
    );

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_PATIENT_CLINICAL_TEXT " +
            "(OPERATING_FACILITY_ID, SPECIMEN_NO, PATIENT_ID, CLINICAL_TEXT_CODE, CLINICAL_TEXT, SERIAL_NO, " +
            "ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
            "MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, ORDER_QUESTIONNAIRE_YN) " +
            "VALUES (:facilityId, :specimenNo, :patientId, :clinicalTextCode, :clinicalText, :serialNo, :userId, " +
            ":userId, SYSDATE, SYSDATE, :wsNo, :facilityId, :wsNo, :facilityId, 'N')",
            nativeQuery = true)
    void insertClinicalText(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") String specimenNo,
            @Param("patientId") String patientId,
            @Param("clinicalTextCode") String clinicalTextCode,
            @Param("clinicalText") String clinicalText,
            @Param("serialNo") String serialNo,
            @Param("userId") String userId,
            @Param("wsNo") String wsNo
    );

}
