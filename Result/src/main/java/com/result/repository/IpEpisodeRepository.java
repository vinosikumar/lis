package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.result.model.IpEpisode;
import java.util.Map;

@Repository
public interface IpEpisodeRepository  extends JpaRepository<IpEpisode, String> {

    @Query(value = "SELECT CUR_WARD_CODE AS curWardCode, 'W' AS printDestnType " +
            "FROM IP_EPISODE " +
            "WHERE FACILITY_ID = :facilityId " +
            "AND PATIENT_ID = :patientId " +
            "AND EPISODE_ID = :episodeId", nativeQuery = true)
	Map<String, Object> findCurWardCodeAndDestnType(@Param("facilityId") String facilityId,
			@Param("patientId") String patientId,@Param("episodeId") String episodeId);

	@Query(value = " SELECT CUR_WARD_CODE AS curWardCode, 'W' AS printDestnType " +
			"            FROM IP_EPISODE " +
			"            WHERE FACILITY_ID = :facilityId " +
			"            AND PATIENT_ID = :patientId " +
			"            AND EPISODE_ID = :episodeId", nativeQuery = true)
	Map<String, Object> findCurWardCodeAndDestnTypeForPrint(@Param("facilityId") String facilityId,
													@Param("patientId") String patientId,
													@Param("episodeId") String episodeId);

	@Query(value = "SELECT BLNG_GRP_ID, BLNG_CLASS_CODE, BILL_TYPE_CODE " + "FROM BL_VISIT_FIN_DTLS "
			+ "WHERE OPERATING_FACILITY_ID = :facilityId " + "AND EPISODE_ID = :episodeId "
			+ "AND VISIT_ID = :visitId", nativeQuery = true)
	Object[] findBillingDetails(@Param("facilityId") String facilityId, @Param("episodeId") String episodeId,
			@Param("visitId") String visitId);
	
	@Query(" FROM IpEpisode i " + "WHERE i.facilityId = :facilityId " + "AND i.patientId = :patientId "
			+ "AND i.episodeId = :episodeId")
	IpEpisode getIpEpisodeDetails(@Param("facilityId") String facilityId,
			@Param("patientId") String patientId, @Param("episodeId") Long episodeId);
	
	@Query(value = "SELECT PHYSICIAN_ID " + "FROM OP_VISIT "
			+ "WHERE FACILITY_ID = COALESCE(:orderedFacilityId, :defaultFacilityId) " + "AND PATIENT_ID = :patientId "
			+ "AND EPISODE_ID = :episodeId " + "AND VISIT_ID = :visitTrf", nativeQuery = true)
	String getPhysicianIdFromOpVisit(@Param("orderedFacilityId") String orderedFacilityId,
			@Param("defaultFacilityId") String defaultFacilityId, @Param("patientId") String patientId,
			@Param("episodeId") Long episodeId, @Param("visitTrf") Long visitTrf);
	
	@Query(value = "SELECT LONG_DESC, STATUS " + "FROM MP_MARITAL_STATUS_LANG_VW " + "WHERE MAR_STATUS_CODE = :vCode "
			+ "AND LANGUAGE_ID = :languageId", nativeQuery = true)
	Map<String, Object> findMaritalStatusByCodeAndLanguage(@Param("vCode") String vCode,
			@Param("languageId") String languageId);

	@Query(value = """
			SELECT SHORT_NAME
			FROM SY_PHYSICIAN_MAST_LANG_VW
			WHERE FACILITY_ID = :facilityId
			AND PHYSICIAN_ID = :physicianId
			AND LANGUAGE_ID = :languageId
			""", nativeQuery = true)
	String findShortNameByPhysicianIdAndFacilityIdAndLanguage(@Param("physicianId") String physicianId,
			@Param("facilityId") String facilityId, @Param("languageId") String languageId);
	
	@Query(value = """
			SELECT SHORT_NAME
			FROM RL_CONSULTANTS_LANG_VW
			WHERE REF_CONSULTANT_ID = :refConsultantId
			AND LANGUAGE_ID = :languageId
			""", nativeQuery = true)
	String findShortNameByRefConsultantIdAndLanguage(@Param("refConsultantId") String refConsultantId,
			@Param("languageId") String languageId);
}
