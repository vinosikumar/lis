package com.result.repository;

import com.result.model.RlSitesLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Repository interface for accessing and performing CRUD operations on the
 * RlSitesLangVw entity. Extends {@link JpaRepository} to provide basic
 * persistence operations.
 * <p>
 * This repository contains a custom query method to retrieve site language
 * details from the RlSitesLangVw view.
 */
@Repository
public interface RlSitesLangVwRepository extends JpaRepository<RlSitesLangVw, String> {

	@Query(value = """
			    SELECT long_desc, NVL(status, '!')
			    FROM RL_SITES_LANG_VW
			    WHERE FACILITY_ID = :facilityId
			      AND SITE_CODE = :siteCode
			      AND language_id = :languageId
			""", nativeQuery = true)
	Map<String, Object> findSiteDescription(@Param("facilityId") String facilityId, @Param("siteCode") String siteCode,
			@Param("languageId") String languageId);


	@Query(value = """
            SELECT LONG_DESC, OUTST_WORK_GROUP_CODE
            FROM RL_OUTST_WORK_GROUP_LANG_VW
            WHERE OPERATING_FACILITY_ID = :facilityId
            AND SECTION_CODE = :sectionCode
            AND NVL(STATUS,'X')<>'S'
            AND LANGUAGE_ID = :languageId
            AND outst_work_group_code IN (
               SELECT outst_work_group_code from rl_user_work_groups
               where operating_facility_id = :facilityId
               and user_id = :userId and section_code = :sectionCode
               and nvl(status,'!') <> 'S' )
            order by 1
			""", nativeQuery = true)
	List<Map<String, Object>> findWorkGroupCode(
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("userId") String userId,
		    @Param("languageId") String languageId);

}
