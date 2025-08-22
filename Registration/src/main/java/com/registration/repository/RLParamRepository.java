package com.registration.repository;

import com.registration.dto.BtReflexBloodGroupTestDTO;
import com.registration.model.RLParam;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public interface RLParamRepository extends JpaRepository<RLParam, Long> {

    @Query("SELECT new com.registration.dto.BtReflexBloodGroupTestDTO(r.bloodGroupTest, r.rhesusTest, r.antibodyTest, r.antibodyScrnTest, r.bloodTypingTestCode) " +
            "FROM RLParam r")
    BtReflexBloodGroupTestDTO findAllRlParams();

    /**
     * Gets the debug flag from RL_PARAM table.
     *
     * @return The debug flag value ('Y' or 'N')
     */
    @Query(value = "SELECT NVL(DEBUG_YN,'N') FROM RL_PARAM", nativeQuery = true)
    Optional<String> findDebugYn();

    @Query("SELECT COALESCE(p.neonateTestCode, p.bloodTypingTestCode) FROM RLParam p")
    String findNeonateOrBloodTypingTestCode();

	@Query(value = """
			SELECT NVL(BL_INTERFACE_YN, 'N')
			FROM RL_PARAM_FOR_FACILITY
			WHERE OPERATING_FACILITY_ID = COALESCE(:facilityId, :paramFacilityId)
			""", nativeQuery = true)
	String findBlInterfaced(@Param("facilityId") String facilityId,
			@Param("paramFacilityId") String paramFacilityId);

	@Query(
			value = "SELECT encounter_id " +
					"FROM ( " +
					"    SELECT c.encounter_id " +
					"    FROM ip_open_episode a, ip_episode c " +
					"    WHERE a.facility_id = c.facility_id " +
					"    AND c.episode_id = a.open_episode_id " +
					"    AND NVL(c.episode_status, '0') != '9' " +
					"    AND c.patient_id = :patientId " +
					"    UNION " +
					"    SELECT c.encounter_id " +
					"    FROM rl_param_for_facility b, ip_episode c " +
					"    WHERE c.discharge_date_time >= TRUNC(SYSDATE) - NVL(b.prev_ip_encounter_allowed, 360) "
					+
					"    AND c.facility_id = b.operating_facility_id(+) " +
					"    AND c.discharge_date_time IS NOT NULL " +
					"    AND NVL(c.episode_status, '0') != '9' " +
					"    AND c.patient_id = :patientId " +
					")",
			nativeQuery = true
	)
	List<String> checkEncounterOpenIp(@Param("patientId") String patientId);

	@Query(
			value = "SELECT PATIENT_ID_LENGTH as ndPatientIdLength , " +
					"       NVL(specimen_length, 13) as ndSpecimenLength , " +
					"       NVL(SPECNO_UNIQUE_IN_ENTPR_YN, 'N') as ndSpecNoUniqueInEntprYn " +
					"FROM RL_PARAM",
			nativeQuery = true
	)
	Map<String, Object> getParams();

	@Query(value = "SELECT NVL(SPECIMEN_LENGTH, :defaultSpecimenLength) "
			+ "FROM RL_PARAM_FOR_FACILITY "
			+ "WHERE Operating_Facility_id = :facilityId", nativeQuery = true)
	Optional<Integer> getSpecimenLengthForFacility(@Param("facilityId") String facilityId,
			@Param("defaultSpecimenLength") int defaultSpecimenLength);
    @Query(value="SELECT * FROM RL_PARAM r", nativeQuery = true)
    RLParam getAllRLParam();

    @Query(value = """
			SELECT c.encounter_id
			FROM ip_open_episode a, ip_episode c
			WHERE a.facility_id = c.facility_id
			AND c.episode_id = a.open_episode_id
			AND NVL(c.episode_status, '0') != '9'
			AND c.patient_id = :patientId
			UNION
			SELECT c.encounter_id
			FROM rl_param_for_facility b, ip_episode c
			WHERE c.discharge_date_time >= TRUNC(SYSDATE) - NVL(b.prev_ip_encounter_allowed, 360)
			AND c.facility_id = b.operating_facility_id(+)
			AND c.discharge_date_time IS NOT NULL
			AND NVL(c.episode_status, '0') != '9'
			AND c.patient_id = :patientId
			""", nativeQuery = true)
    String findEncounterId(@Param("patientId") String patientId);


    @Query(value = "SELECT NVL(dflt_in_copy_to_yn, 'N'), " +
            "       NVL(dflt_op_copy_to_yn, 'N'), " +
            "       NVL(dflt_rf_copy_to_yn, 'N'), " +
            "       NVL(dflt_ex_copy_to_yn, 'N'), " +
            "       NVL(dflt_ds_copy_to_yn, 'N'), " +
            "       NVL(dflt_em_copy_to_yn, 'N'), " +
            "       dflt_copy_to_legend " +
            "FROM RL_PARAM", nativeQuery = true)
    List<Object[]> findCopyToFlagsFallbackRaw();


	@Query(value = "SELECT NVL(a.dflt_in_copy_to_yn, b.dflt_in_copy_to_yn), " +
	        "       NVL(a.dflt_op_copy_to_yn, b.dflt_op_copy_to_yn), " +
	        "       NVL(a.dflt_rf_copy_to_yn, b.dflt_rf_copy_to_yn), " +
	        "       NVL(a.dflt_ex_copy_to_yn, b.dflt_ex_copy_to_yn), " +
	        "       NVL(a.dflt_ds_copy_to_yn, b.dflt_ds_copy_to_yn), " +
	        "       NVL(a.dflt_em_copy_to_yn, b.dflt_em_copy_to_yn), " +
	        "       NVL(a.dflt_copy_to_legend, b.dflt_copy_to_legend) " +
	        "FROM RL_PARAM_FOR_FACILITY a, RL_PARAM b " +
	        "WHERE a.operating_facility_id = :facilityId", nativeQuery = true)
	List<Object[]> findCopyToFlagsRaw(@Param("facilityId") String facilityId);

	@Query(value = "SELECT XMATCH_TEST_CODE as xmatchTestCode, " +
			"NVL(bt_section_code, '%') as btSectionCode, " +
			"blood_group_test as bloodGroupTest, " +
			"rhesus_test as rhesusTest, " +
			"NVL(hmc_yn, 'N') as hmcYn " +
			"FROM RL_PARAM FETCH FIRST 1 ROWS ONLY",
			nativeQuery = true)
	Map<String, Object> fetchRlParamDetails();

	@Query(value = """
            SELECT g.encounter_id
            FROM op_visit g
            LEFT JOIN rl_param_for_facility h
              ON g.facility_id = h.operating_facility_id
            WHERE (SYSDATE - g.visit_regn_date_time) * 24 <=
                  DECODE(NVL(g.ae_visit_yn, 'N'),
                         'N', NVL(h.max_period_ahead_regn_op, (SYSDATE - g.visit_regn_date_time) * 24),
                              NVL(h.max_period_ahead_regn_ae, (SYSDATE - g.visit_regn_date_time) * 24))
              AND NVL(g.visit_status, '0') != '9'
              AND g.patient_id = :patientId
            """,
			nativeQuery = true)
	List<String> findEncounterIdForOutPatient(@Param("patientId") String patientId);

}