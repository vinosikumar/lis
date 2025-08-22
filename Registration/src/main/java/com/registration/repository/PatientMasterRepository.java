package com.registration.repository;

import com.registration.model.PatientMast;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing PatientMast entities. Extends JpaRepository to provide CRUD
 * operations and custom query methods for the RL_PATIENT_MAST table.
 */
@Repository
public interface PatientMasterRepository extends JpaRepository<PatientMast, String> {

  /**
   * Retrieves the actual patient ID from the RL_PATIENT_MAST table based on the provided patient
   * ID.
   *
   * @param patientId the unique identifier of the patient whose actual patient ID needs to be
   *                  retrieved
   * @return the actual patient ID associated with the provided patient ID, or null if no match is
   * found
   */
	@Query(value = "SELECT ACTUAL_PATIENT_ID FROM RL_PATIENT_MAST  WHERE PATIENT_ID = :patientId", nativeQuery = true)
	String findActualPatientIdByPatientId(@Param("patientId") String patientId);

	@Query(value = "SELECT "
			+ "DECODE(:languageId, 'en', short_name, NVL(short_name_loc_lang, short_name)) AS shortName, "
			+ "SEX AS sex, " + "DATE_OF_BIRTH AS dateOfBirth, " + "'R' AS episodeType, "
			+ "REF_SOURCE_CODE AS sourceCode, " + "ACTUAL_PATIENT_ID AS ndActPatId, "
			+ "NVL(actual_dob_yn, 'N') AS ndActualDobYn, " + "NATIONALITY_CODE AS ndNationalityCode, "
			+ "NVL(STATUS, '!') AS pExtPatStatus " + "FROM RL_PATIENT_MAST "
			+ "WHERE PATIENT_ID = :patientId", nativeQuery = true)
	Map<String, Object> findPatientDetailsByR(@Param("patientId") String patientId,
			@Param("languageId") String languageId);

	@Query(value = "SELECT "
			+ "DECODE(:languageId, 'en', short_name, NVL(short_name_loc_lang, short_name)) AS shortName, "
			+ "SEX AS sex, " + "DATE_OF_BIRTH AS dateOfBirth, " + "ACTUAL_PATIENT_ID AS actualPatientId, "
			+ "NVL(actual_dob_yn, 'N') AS actualDobYn, " + "NATIONALITY_CODE AS nationalityCode, "
			+ "NVL(STATUS, '!') AS extPatStatus " + "FROM RL_PATIENT_MAST "
			+ "WHERE PATIENT_ID = :patientId", nativeQuery = true)
	Map<String, Object> findPatientDetails(@Param("patientId") String patientId,
			@Param("languageId") String languageId);

	@Query(value = "SELECT SYSDATE FROM DUAL", nativeQuery = true)
	LocalDateTime getServerDate();

	@Query(value = "SELECT COUNT(*) FROM RL_PATIENT_MARKERS WHERE PATIENT_ID = :patientId", nativeQuery = true)
	Integer countPatientMarkers(@Param("patientId") String patientId);

	@Query(value = "SELECT OR_CHECK_INTERFACED_YN(:applId, :orderCategory, :orderType, :orderCatalog, :facilityId) FROM DUAL", nativeQuery = true)
	String checkInterfacedYn(@Param("applId") String applId,
			@Param("orderCategory") String orderCategory,
			@Param("orderType") String orderType, @Param("orderCatalog") String orderCatalog,
			@Param("facilityId") String facilityId);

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

	@Query(value = "SELECT " + "NVL(reg_possible_before_coll_yn, 'N') AS regPossibleBeforeCollYn, "
			+ "NVL(reflex_susp_test_yn, 'Y') AS suspTestYn, "
			+ "NVL(reflex_non_perfm_test_yn, 'Y') AS nonPerfmTestYn, "
			+ "NVL(label_print_foregnd_yn, 'N') AS labelPrintForegroundYn, "
			+ "NVL(direct_registration_yn, 'N') AS directRegistrationYn, "
			+ "NVL(reg_possible_before_disp_yn, 'N') AS regPossibleBeforeDispYn, "
			+ "NVL(MAX_PERIOD_AHEAD_REGN_OP, 0) AS maxPeriodAheadRegnOp, "
			+ "NVL(MAX_PERIOD_AHEAD_REGN_AE, 0) AS maxPeriodAheadRegnAe, "
			+ "NVL(PREV_IP_ENCOUNTER_ALLOWED, 0) AS prevIpEncounterAllowed, "
			+ "NVL(bl_sample_task_yn, 'N') AS blSampleTaskYn, "
			+ "NVL(ALLOW_REGN_IF_DISCH_BILL_GENTD, 'N') AS allowRegnIfDischBillGentd "
			+ "FROM RL_PARAM_FOR_FACILITY "
			+ "WHERE operating_facility_id = :facilityId", nativeQuery = true)
	Map<String, Object> findFacilityParams(@Param("facilityId") String facilityId);

	@Query(value = "SELECT " + "NVL(DISCHARGE_BILL_GEN_IND, 'N') AS dischargeBillGenInd, "
			+ "NVL(DISCHARGED_YN, 'N') AS dischargedYn " + "FROM BL_EPISODE_FIN_DTLS "
			+ "WHERE OPERATING_FACILITY_ID = NVL(:orderFacilityId, :facilityId) "
			+ "AND EPISODE_TYPE = :episodeType "
			+ "AND EPISODE_ID = :episodeId", nativeQuery = true)
	Map<String, Object> findDischargeDetails(@Param("orderFacilityId") String orderFacilityId,
			@Param("facilityId") String facilityId, @Param("episodeType") String episodeType,
			@Param("episodeId") String episodeId);

	@Query(value = "SELECT REFRL_PAT_SERIES FROM RL_PARAM", nativeQuery = true)
	String getReferralPatSeries();

	@Query(value = "SELECT REF_PAT_ID_FILTERED, ACTUAL_PATIENT_ID, REF_SOURCE_CODE "
			+ "FROM RL_PATIENT_MAST WHERE PATIENT_ID = :patientId", nativeQuery = true)
	Optional<Object[]> findPatientDetails(@Param("patientId") String patientId);

	@Query(value = "SELECT COUNT(*) FROM RL_PATIENT_MAST "
			+ "WHERE REF_PAT_ID_FILTERED LIKE :filteredRefPatId% "
			+ "AND REF_SOURCE_CODE IN (SELECT REFERRAL_CODE FROM RL_REFERRAL WHERE REFERRAL_PREFIX = :referralPrefix)", nativeQuery = true)
	int countReferralPatients(@Param("filteredRefPatId") String filteredRefPatId,
			@Param("referralPrefix") String referralPrefix);

	@Query(value = "SELECT COUNT(*) FROM RL_PATIENT_MAST "
			+ "WHERE REF_PAT_ID_FILTERED = :filteredRefPatId "
			+ "AND REF_SOURCE_CODE IN (SELECT REFERRAL_CODE FROM RL_REFERRAL WHERE REFERRAL_PREFIX = :referralPrefix)", nativeQuery = true)
	int countExactReferralPatients(@Param("filteredRefPatId") String filteredRefPatId,
			@Param("referralPrefix") String referralPrefix);

	@Query(value = "SELECT COUNT(*) FROM PR_HIGH_RISK_CONDITION WHERE PATIENT_ID = :patientId AND CLOSE_DATE IS NULL", nativeQuery = true)
	int countHighRiskConditions(@Param("patientId") String patientId);

	@Query(value = "SELECT COUNT(*) FROM RL_EXT_PAT_HIGH_RISK_CONDITION WHERE PATIENT_ID = :patientId AND CLOSE_DATE IS NULL", nativeQuery = true)
	int countExtHighRiskConditions(@Param("patientId") String patientId);
}

