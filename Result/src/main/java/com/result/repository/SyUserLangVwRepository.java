package com.result.repository;

import com.result.model.SyUserLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface SyUserLangVwRepository extends JpaRepository<SyUserLangVw, String> {

	@Query(value = """
			SELECT USER_ID, USERNAME
			   FROM SY_USER_LANG_VW
			   WHERE FACILITY_ID = :facilityId
			     AND USER_ID IN (
			            SELECT DISTINCT USER_ID
			                      FROM RL_USER_DEPT
			                      WHERE NVL (STATUS, 'X') NOT IN ('D', 'S')
			                        AND FACILITY_ID = :facilityId
			                        )
			     AND LANGUAGE_ID = :languageId
			     AND NVL(STATUS, 'E') = 'E'
			ORDER BY USERNAME
			""", nativeQuery = true)
	List<Map<String, Object>> findNotifyByUser(@Param("facilityId") String facilityId,
			@Param("languageId") String languageId);

	@Query(value = """
			SELECT NVL(MODIFY_RESULT_YN,'N') as MODIFY_RESULT_YN , NVL(PRINT_DRAFT_REPORT_YN,'N') as PRINT_DRAFT_REPORT_YN FROM RL_USER_DEPT
			WHERE OPERATING_FACILITY_ID = :facilityId
			AND USER_ID = :user
			AND section_code = :sectionCode """, nativeQuery = true)
	Map<String, Object> findResultAndPrintDraft(@Param("facilityId") String facilityId, @Param("user") String user,
			@Param("sectionCode") String sectionCode);

	@Query(value = """
    SELECT COUNT(*) FROM SY_USER_LANG_VW u
    WHERE u.FACILITY_ID = :facilityId
      AND u.LANGUAGE_ID = :languageId
      AND COALESCE(u.STATUS, 'E') = 'E'
      AND u.USER_ID = :notifyTo
      AND u.USER_ID IN (
          SELECT DISTINCT r.USER_ID
          FROM RL_USER_DEPT r
          WHERE COALESCE(r.STATUS, 'X') NOT IN ('D', 'S')
            AND r.ADDED_FACILITY_ID = :facilityId
      )
    """, nativeQuery = true)
	int countValidNotifyUsers(
			@Param("notifyTo") String notifyTo,
			@Param("facilityId") String facilityId,
			@Param("languageId") String languageId
	);

	@Query(value = """
			SELECT NVL(MODIFY_RESULT_YN,'N') as MODIFY_RESULT_YN , NVL(PRINT_DRAFT_REPORT_YN,'N') FROM RL_USER_DEPT
			WHERE OPERATING_FACILITY_ID = :facilityId
			AND USER_ID = :user
			AND section_code = :sectionCode """, nativeQuery = true)
	Map<String, Object> findModifyResult(@Param("facilityId") String facilityId, @Param("user") String user,
												@Param("sectionCode") String sectionCode);

}
