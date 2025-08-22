package com.result.repository;

import com.result.model.ResultTextCodeLangView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ResultTextCodeLangViewRepository extends JpaRepository<ResultTextCodeLangView, String> {

    @Query(value = """
        SELECT short_desc, result_text_code, result_text, diagnosis_yn, cancer_register_yn
        FROM rl_result_text_code_lang_vw
        WHERE NVL(status, '!') <> 'S'
        AND section_code = (SELECT SECTION_CODE FROM RL_TEST_CODE WHERE TEST_CODE = :testCode)
        AND language_id = :languageId
        AND (:searchKeyword IS NULL
        OR result_text_code = :searchKeyword)
        ORDER BY 1
    """, nativeQuery = true)
    List<Object[]> findFilteredResults(@Param("testCode") String testCode, @Param("languageId") String languageId, @Param("searchKeyword") String searchKeyword);

    @Query(value = "SELECT A.SHORT_DESC, A.RESULT_TEXT_CODE, A.RESULT_TEXT, A.DIAGNOSIS_YN, A.CANCER_REGISTER_YN, B.SEQ_NO " +
            "FROM RL_RESULT_TEXT_CODE_LANG_VW A, RL_RESULT_TEXT_FOR_TEST B " +
            "WHERE A.RESULT_TEXT_CODE = B.RESULT_TEXT_CODE " +
            "AND A.SECTION_CODE = B.SECTION_CODE " +
            "AND B.TEST_CODE = :testCode " +
            "AND NVL(A.STATUS, '!') <> 'S' " +
            "AND A.LANGUAGE_ID = :languageId " +
            "AND A.SECTION_CODE = (SELECT SECTION_CODE " +
            "FROM RL_TEST_CODE " +
            "WHERE TEST_CODE = :testCode) " +
            "AND (:searchKeyword IS NULL " +
            "OR B.RESULT_TEXT_CODE = :searchKeyword " +
            "OR A.RESULT_TEXT_CODE = :searchKeyword) " +
            "ORDER BY B.SEQ_NO, A.SHORT_DESC", nativeQuery = true)
    List<Object[]> getResultTextDetails(@Param("testCode") String testCode, @Param("languageId") String languageId, @Param("searchKeyword") String searchKeyword);
    
	@Query(value = "SELECT A.SHORT_DESC " + "FROM RL_RESULT_TEXT_CODE_LANG_VW A"
			+ " WHERE section_code = (SELECT SECTION_CODE FROM RL_TEST_CODE WHERE TEST_CODE = :testCode)"
			+ " AND language_id= :languageId" + " AND RESULT_TEXT_CODE= :resultTextCode", nativeQuery = true)
	String getShortDescByResultTextCode(@Param("testCode") String testCode,
			@Param("resultTextCode") String resultTextCode, @Param("languageId") String languageId);

	@Query(value = "SELECT A.SHORT_DESC, A.STATUS " +
			"FROM RL_USER_MARKER_LANG_VW A " +
			"WHERE OPERATING_FACILITY_ID = :facilityId " +
			"AND language_id = :languageId " +
			"AND USER_MARKER_CODE = :userMarkerCode", nativeQuery = true)
	Map<String, Object> getShortDescAndStatus(@Param("userMarkerCode") String userMarkerCode,
			@Param("languageId") String languageId, @Param("facilityId") String facilityId);

	@Query(value = "SELECT RESULT_TEXT_CODE, SHORT_DESC " +
			"FROM RL_RESULT_TEXT_CODE_LANG_VW " +
			"WHERE RESULT_TEXT_CODE IN (:codes)", nativeQuery = true)
	List<Object[]> getDescriptionsByCodes(@Param("codes") List<String> resultTextCodes);

}