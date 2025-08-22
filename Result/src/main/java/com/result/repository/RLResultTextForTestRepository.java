package com.result.repository;

import com.result.model.RLResultTextForTest;
import com.result.model.ResultTextCodeLangView;
import com.result.model.compositekeys.RLResultTextForTestId;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RLResultTextForTestRepository extends JpaRepository<RLResultTextForTest, RLResultTextForTestId> {

    @Query(value = "SELECT COUNT(RESULT_TEXT_CODE) FROM RL_RESULT_TEXT_FOR_TEST WHERE TEST_CODE = :testCode AND SECTION_CODE = (SELECT SECTION_CODE FROM RL_TEST_CODE WHERE TEST_CODE = :testCode)", nativeQuery = true)
    int countResultTextCodesByTestCodeAndSectionCode(@Param("testCode") String testCode);

    @Query(value = """
            SELECT COUNT(1) 
            FROM RL_RESULT_MODIFY_REASON 
            WHERE SPECIMEN_NO = :specimenNo 
            AND OPERATING_FACILITY_ID = :facilityId
            """, nativeQuery = true)
    int getModificationCount(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);
    
	@Query(value = """
			SELECT MODIFY_LOG_SEQ_NO FROM RL_RESULT_MODIFY_REASON WHERE SPECIMEN_NO= :specimenNo AND OPERATING_FACILITY_ID = :facilityId AND ROWNUM = 1
			""", nativeQuery = true)
	Optional<String> getModifyLogSeqNoBySepcimen(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

    @Query(value = """
    SELECT COUNT(*)
    FROM RL_RESULT_TEXT_FOR_TEST r
    WHERE r.TEST_CODE = :testCode
      AND r.SECTION_CODE = (
          SELECT t.SECTION_CODE
          FROM RL_TEST_CODE t
          WHERE t.TEST_CODE = :testCode
      )
""", nativeQuery = true)
    Long countResultTextByTestCode(@Param("testCode") String testCode);

    @Query(value = """
     SELECT r.RESULT_TEXT AS resultText,
               r.SHORT_DESC AS shortDesc,
               r.CANCER_REGISTER_YN AS cancerRegisterYn,
               r.STATUS AS status,
               r.DIAGNOSIS_YN AS diagnosisYn
    FROM RL_RESULT_TEXT_CODE_LANG_VW r
    WHERE r.SECTION_CODE = (
        SELECT t.SECTION_CODE
        FROM RL_TEST_CODE t
        WHERE t.TEST_CODE = :testCode
    )
    AND r.RESULT_TEXT_CODE = :resultTextCode
    AND r.LANGUAGE_ID = :languageId
""", nativeQuery = true)
    List<Object[]> findResultTextWithoutValidation(
            @Param("testCode") String testCode,
            @Param("resultTextCode") String resultTextCode,
            @Param("languageId") String languageId
    );


    @Query(value = """
        SELECT r.RESULT_TEXT AS resultText,
               r.SHORT_DESC AS shortDesc,
               r.CANCER_REGISTER_YN AS cancerRegisterYn,
               r.STATUS AS status,
               r.DIAGNOSIS_YN AS diagnosisYn
        FROM RL_RESULT_TEXT_CODE_LANG_VW r
        WHERE r.SECTION_CODE = (
            SELECT t.SECTION_CODE FROM RL_TEST_CODE t WHERE t.TEST_CODE = :testCode
        )
        AND r.RESULT_TEXT_CODE = :resultTextCode
        AND r.RESULT_TEXT_CODE IN (
            SELECT f.RESULT_TEXT_CODE
            FROM RL_RESULT_TEXT_FOR_TEST f
            WHERE f.TEST_CODE = :testCode
              AND f.SECTION_CODE = (
                  SELECT t2.SECTION_CODE FROM RL_TEST_CODE t2 WHERE t2.TEST_CODE = :testCode
              )
        )
        AND r.LANGUAGE_ID = :languageId
    """, nativeQuery = true)
    List<Object[]> findResultTextWithValidation(
            @Param("testCode") String testCode,
            @Param("resultTextCode") String resultTextCode,
            @Param("languageId") String languageId
    );
}