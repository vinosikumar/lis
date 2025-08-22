package com.result.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlOutstWorkGroupLangVw;

@Repository
public interface RlOutstWorkGroupLangVwRepository extends JpaRepository<RlOutstWorkGroupLangVw, String> {

	@Query(value = """
			    SELECT long_desc as longDesc, user_marker_code as userMarkerCode
			    FROM rl_user_marker_lang_vw
			    WHERE operating_facility_id = :facilityId
			      AND anatomy_user_marker_yn = 'Y'
			      AND language_id = :languageId
			""", nativeQuery = true)
	List<Map<String, Object>> getListOfHistologyMarker(@Param("facilityId") String facilityId,
			@Param("languageId") String languageId);
	@Query(value = """
		    SELECT short_desc as description, user_marker_code as userMarkerCode
		    FROM rl_user_marker_lang_vw
		    WHERE operating_facility_id = :facilityId
		      AND    NVL(status, 'X') <> 'S'
		      AND language_id = :languageId
		""", nativeQuery = true)
	List<Map<String, Object>> getListOfUserMarker(@Param("facilityId") String facilityId,
			@Param("languageId") String languageId);
	
	@Query("SELECT COALESCE(w.status, 'X') " +
			   "FROM RlOutstWorkGroupLangVw w " +
			   "WHERE w.operatingFacilityId = :facilityId " +
			   "AND w.sectionCode = :sectionCode " +
			   "AND w.outstWorkGroupCode = :workGroupCode " +
			   "AND w.outstWorkGroupCode IN ( " +
			   "    SELECT u.id.outstWorkGroupCode FROM RlUserWorkGroups u " +
			   "    WHERE u.id.operatingFacilityId = :facilityId " +
			   "    AND u.id.userId = :userId " +
			   "    AND u.id.sectionCode = :sectionCode " +
			   ") " +
			   "AND w.languageId = :languageId")
		Optional<String> findWorkGroupStatus(
				@Param("facilityId") String facilityId,
				@Param("sectionCode") String sectionCode,
				@Param("workGroupCode") String workGroupCode,
				@Param("userId") String userId,
				@Param("languageId") String languageId);

}
