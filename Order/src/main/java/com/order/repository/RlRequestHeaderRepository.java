package com.order.repository;

import com.order.model.RequestHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository for RL_REQUEST_HEADER.
 */
@Repository
public interface RlRequestHeaderRepository extends JpaRepository<RequestHeader, Long> {


    /**
     * Gets ref spec no and ordering doctor name.
     *
     * @param specimenNo the specimen no
     * @param facilityId the facility id
     * @return the ref spec no and ordering doctor name
     */
    @Query("SELECT r FROM RequestHeader r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId")
    RequestHeader getRefSpecNoAndOrderingDoctorName(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

    /**
     * Find spec regd date time by specimen no and facility id date.
     *
     * @param specimenNo the specimen no
     * @param facilityId the facility id
     * @return the date
     */
    @Query("SELECT r.specRegdDateTime " +
        "FROM RequestHeader r " +
        "WHERE r.specimenNo = :specimenNo " +
        "AND r.operatingFacilityId = :facilityId "+
        "AND r.specRegdDateTime < CURRENT_TIMESTAMP")
    Date findSpecRegdDateTimeBySpecimenNoAndFacilityId(
        @Param("specimenNo") String specimenNo,
        @Param("facilityId") String facilityId);

    @Query(value = """
        SELECT
            r.SPECIMEN_NO,
            r.SPEC_REGD_DATE_TIME,
            r.PATIENT_ID,
            r.EPISODE_TYPE,
            r.SOURCE_CODE,
            r.URGENT_INDICATOR,
            r.CATEGORY_CODE,
            r.CATEGORY_YEAR,
            r.CATEGORY_NUMBER,
            DECODE(:languageId, 'en', pm.SHORT_NAME, NVL(pm.SHORT_NAME_LOC_LANG, pm.SHORT_NAME)) AS ND_LONG_NAME,
            CASE
                WHEN pm.SEX = 'F' THEN 'Female'
                WHEN pm.SEX = 'M' THEN 'Male'
                ELSE 'UNKNOWN'
            END AS ND_SEX,
            NVL(
                (SELECT DISTINCT UNIT_NO
                 FROM BD_LAB_SCREEN_GROUP_DTL b
                 WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                 AND b.PERFORMING_FACILITY_ID = :facilityId),
                (SELECT DISTINCT UNIT_NO
                 FROM BT_LAB_SCREEN_GROUP_DTL bt
                 WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                 AND bt.PERFORMING_FACILITY_ID = :facilityId)
            ) AS ND_UNIT_NO
        FROM RL_REQUEST_HEADER r
        LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
        AND r.SECTION_CODE = :sectionCode
        ORDER BY r.SPECIMEN_NO, r.PATIENT_ID
    """, nativeQuery = true)
    List<Object[]> getListOfSpecimenResults(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode, @Param("languageId") String languageId);

    @Query("SELECT r.assignTo as assignTo, r.categoryNumber as categoryNumber " +
    	       "FROM RequestHeader r " +
    	       "WHERE r.specimenNo = :specimenNo " +
    	       "AND r.operatingFacilityId = :facilityId")
    	Map<String, Object> findAssignToBySpecimenNoAndFacilityId(
    	    @Param("specimenNo") String specimenNo,
    	    @Param("facilityId") String facilityId);

    @Query(value = "SELECT * FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    Optional<RequestHeader> getSpecimenDetailsBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo , @Param("facilityId") String facilityId);

    @Query(value = "SELECT 'Y' FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    String checkSpecimenRegisteredYN(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

    @Query(value = """
            SELECT
                A.UNIT_NO,
                A.PRODUCT_CODE,
                A.SCREEN_TEST_CODE,
                A.SCREEN_TEST_CODE AS TEST_CODE,
                A.STATUS,
                A.ADDED_DATE
            FROM
                BD_LAB_SCREEN_GROUP_DTL A
            WHERE
                A.UNIT_NO = :unitNo
            AND A.PRODUCT_CODE = :productCode
            AND A.PERFORMING_FACILITY_ID = :facilityId
            AND A.SECTION_CODE = :sectionCode
            AND NVL(A.STATUS, 'RO') = 'RO'
        """, nativeQuery = true)
        List<Object[]> findByCriteriaNative(
                @Param("unitNo") String unitNo,
                @Param("productCode") String productCode,
                @Param("sectionCode") String sectionCode,
                @Param("facilityId") String facilityId
        );


    @Query("SELECT COUNT(r) FROM RequestHeader r " +
        "WHERE r.patientId = :patientId " +
        "AND r.specimenNo <> :specimenNo " +
        "AND r.sectionCode IN ('P', 'C') " +
        "AND r.operatingFacilityId = :facilityId " +
        "AND :ndSectionCode IN ('P', 'C')")
    int countPreviousSpecimens(
        @Param("patientId") String patientId,
        @Param("specimenNo") String specimenNo,
        @Param("facilityId") String facilityId,
        @Param("ndSectionCode") String ndSectionCode);


    @Query(value = "SELECT ORDER_ID FROM RL_REQUEST_HEADER " + "WHERE SPECIMEN_NO = :specimenNo "
            + "AND OPERATING_FACILITY_ID = :facilityId " + "AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String findOrderId(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
                     @Param("sectionCode") String sectionCode);

    @Query(value = """
    SELECT ASSIGN_TO as assignTo
    FROM RL_REQUEST_HEADER
    WHERE SPECIMEN_NO = :specimenNo 
      AND OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
    String findAssignedTo(@Param("specimenNo") String specimenNo,
                          @Param("facilityId") String facilityId);

    @Query(value = """
    SELECT USER_ID 
    FROM RL_ASSIGN_TO_USERS
    WHERE OPERATING_FACILITY_ID = :facilityId
      AND SECTION_CODE = :sectionCode
      AND NVL(SPECIMEN_NO, 0) = NVL(:specimenNo, 0)
      AND NVL(ORDER_ID, 'N') = NVL(:orderId, 'N')
      AND NVL(DEFAULT_YN, 'N') = 'Y'
    """, nativeQuery = true)
    String findAssignedUser(@Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode,
                            @Param("specimenNo") String specimenNo,
                            @Param("orderId") String orderId);


    @Query(value = "SELECT rrh.SPEC_REGD_DATE_TIME  FROM RL_REQUEST_HEADER rrh WHERE rrh.SPECIMEN_NO = :specimenNo ", nativeQuery = true)
    Date getSpecRegisterDate(@Param("specimenNo") String specimenNo);




}

