package com.order.repository;

import com.order.model.PatientMast;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Patient master repository.
 */
@Repository
public interface PatientMasterRepository extends JpaRepository<PatientMast, String> {

    /**
     * Find actual patient id by patient id string.
     *
     * @param patientId the patient id
     * @return the string
     */
    @Query(value = "SELECT ACTUAL_PATIENT_ID FROM RL_PATIENT_MAST  WHERE PATIENT_ID = :patientId", nativeQuery = true)
    String findActualPatientIdByPatientId(@Param("patientId") String patientId);

	@Query("""
			    SELECT
			        COALESCE(p.sex, 'U') as sex,
			        p.dateOfBirth as dob,
			        p.nationalityCode as nationalityCode
			    FROM PatientMast p
			    WHERE p.patientId = :patientId
			""")
	Map<String, Object> findPatientDetailsById(@Param("patientId") String patientId);

	@Query(value = """
			    SELECT
			        A.OPERATING_FACILITY_ID,
			        A.UNIT_NO,
			        A.PRODUCT_CODE,
			        A.PAT_DONOR_ID,
			        A.BT_BD_INDICATOR,
			        A.SAMPLE_TYPE,
			        A.ADDED_BY_ID,
			        A.MODIFIED_BY_ID,
			        A.ADDED_DATE,
			        A.MODIFIED_DATE,
			        A.ADDED_AT_WS_NO,
			        A.MODIFIED_AT_WS_NO,
			        A.ADDED_FACILITY_ID,
			        A.MODIFIED_FACILITY_ID
			    FROM rl_screen_units_outstand A
			    WHERE A.unit_no = :specimenNo
			    AND (A.UNIT_NO, A.PRODUCT_CODE) IN (
			        (SELECT C.UNIT_NO, C.PRODUCT_CODE
			         FROM BD_LAB_SCREEN_GROUP_DTL C
			         WHERE C.UNIT_NO = A.UNIT_NO
			           AND C.PRODUCT_CODE = A.PRODUCT_CODE
			           AND C.OPERATING_FACILITY_ID = A.OPERATING_FACILITY_ID
			           AND C.performing_facility_id = :facilityId
			           AND NVL(C.STATUS, 'RO') = 'RO')
			        UNION
			        (SELECT D.UNIT_NO, D.PRODUCT_CODE
			         FROM BT_LAB_SCREEN_GROUP_DTL D
			         WHERE D.UNIT_NO = A.UNIT_NO
			           AND D.PRODUCT_CODE = A.PRODUCT_CODE
			           AND D.OPERATING_FACILITY_ID = A.OPERATING_FACILITY_ID
			           AND D.performing_facility_id = :facilityId
			           AND NVL(D.STATUS, 'RO') = 'RO')
			    )
			""", nativeQuery = true)
	List<Object[]> findScreenUnitDetails(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = """
			SELECT
			    NVL(d.SEX, 'U') AS sex,
			    NVL(d.DATE_OF_BIRTH as dob,
			    d.PATIENT_ID as patientId,
			    d.NATIONALITY_CODE as nationalityCode
			FROM BD_DONOR_MAST d
			WHERE d.DONOR_ID = :donorId
			""", nativeQuery = true)
	Map<String, Object> findDonorDetailsById(@Param("donorId") String donorId);

	@Query(value = "SELECT SCREEN_PATIENT_ID FROM BT_PARAM FETCH FIRST 1 ROWS ONLY", nativeQuery = true)
	Optional<String> findScreenPatientId();
}