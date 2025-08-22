package com.result.repository;

import com.emlis.common.dto.BloodTestDTO;
import com.result.dto.SequenceTypesProjection;
import com.result.model.RlParam;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Rl param repository.
 */
public interface RlParamRepository extends JpaRepository<RlParam, String> {

    /**
     * Gets nd hmc yn value.
     *
     * @return the nd hmc yn value
     */
    @Query(value = " SELECT NVL(HMC_YN,'N') FROM RL_PARAM", nativeQuery = true)
    String getNdHmcYNValue();

	@Query(value = """
			SELECT
			    low_value_ind AS lowValueInd,
			    high_value_ind AS highValueInd,
			    xmatch_test_code AS xmatchTestCode,
			    NVL(specimen_length, 13) AS specimenLength
			FROM RL_PARAM
			""", nativeQuery = true)
	Map<String, Object> getRlParamData();

	@Query(value = "SELECT nvl(a.print_disch_pat_result_yn,b.print_disch_pat_result_yn),  " +
			"                                   nvl(a.print_inpatient_yn,b.print_inpatient_yn), " +
			"                                    nvl(a.print_outpatient_yn,b.print_outpatient_yn), " +
			"                                    nvl(a.print_referral_yn,b.print_referral_yn), " +
			"                                    nvl(a.print_external_yn,b.print_external_yn) " +
			"                  FROM  RL_PARAM_FOR_FACILITY A , RL_PARAM B " +
			"                  WHERE OPERATING_FACILITY_ID = :facilityId ", nativeQuery = true)
	Object[] getPrintDetails(@Param("facilityId")String facilityId);

	@Query(value = "   SELECT NVL(print_disch_pat_result_yn, 'N'), NVL(print_inpatient_yn, 'N'), " +
			"                             NVL(print_outpatient_yn, 'N'), NVL(print_referral_yn, 'N'), " +
			"                             NVL(print_external_yn, 'N') " +
			"                    FROM RL_PARAM ", nativeQuery = true)
	Object[] getPrintDetailsWhileNoDataFound(@Param("facilityId")String facilityId);
	@Query("SELECT NVL(r.lowValueInd, 'N'), NVL(r.highValueInd, 'N'), " +
			"NVL(r.xmatchTestCode, 'N'), NVL(r.specimenLength, 13) " +
			"FROM RlParam r")
	List<Object[]> getRlParamValues();
	
	@Query(value = "SELECT xmatch_test_code, " + "NVL(specimen_length, 13) "
			+ "FROM RL_PARAM", nativeQuery = true)
	String findXmatchCode();

	@Query("SELECT rp from RlParam rp")
	Optional<RlParam> findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn();
	
	@Query(value = "SELECT RBC_PHENO_TYPE_TEST FROM RL_PARAM", nativeQuery = true)
	String findRbcPhenoTypeTest();

	@Query(value = """
    SELECT BT_SECTION_CODE FROM RL_PARAM
    """, nativeQuery = true)
	String findBtSectionCode();

	@Query(value = "SELECT NVL(USE_LB_PAT_MASTER_YN, 'N') FROM RL_PARAM", nativeQuery = true)
	String getUseLbPatMasterYn();

	@Query(value = "SELECT BT_SECTION_CODE FROM RL_PARAM", nativeQuery = true)
	String getBtSectionCode();

	@Query(value="""
			SELECT new com.patient.dto.BloodTestDTO( " +
			"r.bloodGroupTest, r.rhesusTest, r.antibodyTest, r.btSectionCode, " +
			"r.g6pdTest, r.siccTest, r.rhPhenoTypeTest, r.antibodyScrnTest, " +
			"r.antibodyPosResult, COALESCE(r.hmcYn, 'N'), r.rbcPhenoTypeTest) " +
			"FROM RL_PARAM r""", nativeQuery = true)
	BloodTestDTO findAllBloodTestParams();

	@Query("SELECT r.bloodGroupTest FROM RlParam r")
	Optional<String> findBloodGroupTest();

	@Query("SELECT r.rhesusTest FROM RlParam r")
	Optional<String> findRhesusTest();

	@Query("SELECT r.rhPhenoTypeTest FROM RlParam r")
	String findRhPhenoTypeTest();

	@Query("SELECT COALESCE(r.hmcYn, 'N') FROM RlParam r")
	String findHmcYnOrDefault();

	@Query("select COALESCE(r.siccTest, '!!!!') , COALESCE(r.g6pdTest,'!!!!') from RlParam r")
	String[] getTestParams();


	@Query(value = "SELECT USERENV('SESSIONID') FROM DUAL", nativeQuery = true)
	String getSessionId();

	@Query(value = "SELECT SYSDATE FROM DUAL", nativeQuery = true)
	Date getServerDate();

	@Query(value = "SELECT COUNT(*) " +
			"FROM SM_FUNCTION_CONTROL fc, SM_SITE_PARAM sp " +
			"WHERE fc.SITE_ID = sp.CUSTOMER_ID " +
			"AND fc.FUNCTIONALITY_ID = 'BARCODE_SCANNING_APPLICABLE'",
			nativeQuery = true)
	int getBarcodeScanningApplicableCount();

	@Query(
			value = "SELECT e.specialty, e.encounter_class " +
					"FROM pr_encounter e " +
					"WHERE e.patient_id = :patientId " +
					"AND e.encounter_id = :encounterId " +
					"AND e.facility_id = :facilityId",
			nativeQuery = true
	)
	Object[] findSpecialtyAndClassByPatientAndEncounterAndFacility(
			@Param("patientId") String patientId,
			@Param("encounterId") String encounterId,
			@Param("facilityId") String facilityId
	);

	@Query(value = """
			    SELECT low_value_ind as lowValueInd, high_value_ind as highValueInd, xmatch_test_code as xMatchTestCode,
			     			 NVL(specimen_length, 13) as specimenLength
			    FROM   RL_PARAM
			""",nativeQuery = true)
	Map<String,Object> getDefaultValueFOrInterfaceFlags();

	@Query("SELECT " +
			"COALESCE(r.sampleSequenceType, 'N') AS sampleSequenceType, " +
			"COALESCE(r.blockSequenceType, 'N') AS blockSequenceType, " +
			"COALESCE(r.slideSequenceType, 'N') AS slideSequenceType " +
			"FROM RlParam r")
	SequenceTypesProjection getHistoSequenceTypes();

}