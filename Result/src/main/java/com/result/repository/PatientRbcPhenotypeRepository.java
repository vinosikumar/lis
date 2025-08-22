package com.result.repository;

import com.result.model.BtPatientRbcPhenotype;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientRbcPhenotypeRepository extends JpaRepository<BtPatientRbcPhenotype, String> {

    @Query(value = "SELECT COUNT(*) FROM BT_PATIENT_RBC_PHENOTYPE WHERE PATIENT_ID = :patientId",nativeQuery = true)
    int countRbcPhenotypesByPatientId(@Param("patientId") String patientId);

    @Query(value = "SELECT COUNT(*) " +
            "FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "WHERE SM_FUNCTION_CONTROL.SITE_ID = SM_SITE_PARAM.CUSTOMER_ID " +
            "AND MODULE_ID = 'BT' " +
            "AND FUNCTIONALITY_ID = 'BT_RBC_PHENO_TYPE'", nativeQuery = true)
    Long getRbcPhenotypeCount();

	@Query(value = """
			SELECT
			    SUBSTR(B.allowable_comment_code, 1, 4) AS allowable_comment_prefix,
			    A.result_comment, B.mdro_yn, B.notify_yn, B.prompt_comment_yn, B.review_yn
			FROM
			    rl_result_comment_code_lang_vw A
			JOIN
			    rl_allowable_comment_code B
			    ON A.result_comment_code = B.allowable_comment_code
			WHERE
			    (:searchKeyword IS NULL OR :searchKeyword = '' OR
			     LOWER(B.allowable_comment_code) LIKE '%' || LOWER(:searchKeyword) || '%' )
			    AND A.section_code = :sectionCode
			    AND B.test_code = :testCode
			    AND A.language_id = :languageId
			    AND (A.status IS NULL OR A.status != 'S')
			ORDER BY A.result_comment
			""", nativeQuery = true)
	List<Object[]> getResultComments(
			@Param("sectionCode") String sectionCode,
			@Param("testCode") String testCode,
			@Param("languageId") String languageId,
			@Param("searchKeyword") String searchKeyword);


	@Query(value = """
			SELECT count(*)
			 FROM SM_FUNCTION_CONTROL,sm_site_param
			 WHERE SM_FUNCTION_CONTROL.SITE_ID= SM_SITE_PARAM.CUSTOMER_ID
			 AND FUNCTIONALITY_ID='RL_SPECIMEN_TAT_CUTOFF'
			""", nativeQuery = true)
	long findNearCrossTat();

    @Query(value = "SELECT A.RESULT_COMMENT, A.STATUS "
			+ "FROM RL_RESULT_COMMENT_CODE_LANG_VW A, RL_ALLOWABLE_COMMENT_CODE B " + "WHERE B.TEST_CODE = :testCode "
			+ "  AND B.ALLOWABLE_COMMENT_CODE = :resultCommentCode " + "  AND A.SECTION_CODE = :ndSectionCode "
			+ "  AND A.language_id = :languageId "
			+ "  AND A.RESULT_COMMENT_CODE = B.ALLOWABLE_COMMENT_CODE", nativeQuery = true)
	List<Object[]> getResultCommentDesc(@Param("testCode") String testCode,
			@Param("resultCommentCode") String resultCommentCode, @Param("ndSectionCode") String ndSectionCode,
			@Param("languageId") String languageId);
	
	@Query(value = "SELECT blood_group, rhesus_code, antibody_code1 " + "FROM bt_patient_blgrp_rh_ant "
			+ "WHERE patient_id = :patientId", nativeQuery = true)
	List<Object[]> findBloodGroupDetailsByPatientId(@Param("patientId") String patientId);
	
	@Query(value = "SELECT AC.ALLOWABLE_COMMENT_CODE, RC.RESULT_COMMENT "
			+ "FROM RL_ALLOWABLE_COMMENT_CODE AC, RL_RESULT_COMMENT_CODE RC " + "WHERE AC.TEST_CODE = :testCode "
			+ "AND AC.ALLOWABLE_COMMENT_CODE = RC.RESULT_COMMENT_CODE " + "AND AC.PROMPT_COMMENT_YN = 'Y' "
			+ "AND RC.SECTION_CODE = :sectionCode " + "ORDER BY AC.SERIAL_NO", nativeQuery = true)
	List<Object[]> fetchTestComments(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

	@Query(value = """
    SELECT COUNT(A.result_comment)
    FROM rl_result_comment_code_lang_vw A
    JOIN rl_allowable_comment_code B
      ON A.result_comment_code = B.allowable_comment_code
    WHERE A.section_code = :sectionCode
      AND B.test_code = :testCode
      AND A.language_id = :languageId
    """, nativeQuery = true)
	Long countResultComments(
			@Param("sectionCode") String sectionCode,
			@Param("testCode") String testCode,
			@Param("languageId") String languageId);


	@Query(value = """
    SELECT COUNT(*)
    FROM rl_result_comment_code_lang_vw A
    JOIN rl_allowable_comment_code B
      ON A.result_comment_code = B.allowable_comment_code
    WHERE A.section_code = :sectionCode
      AND B.test_code = :testCode
      AND A.language_id = :languageId
      AND A.status = 'S'
      AND (LOWER(B.allowable_comment_code) = LOWER(:searchKeyword)
           OR LOWER(A.result_comment) = LOWER(:searchKeyword))
    """, nativeQuery = true)
	Long countSuspendedComments(
			@Param("sectionCode") String sectionCode,
			@Param("testCode") String testCode,
			@Param("languageId") String languageId,
			@Param("searchKeyword") String searchKeyword);


}