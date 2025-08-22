package com.first_review.repository;

import com.first_review.model.BtPatientRbcPhenotype;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientRbcPhenotypeRepository extends JpaRepository<BtPatientRbcPhenotype,String> {

    @Query(value = """
        SELECT
            SUBSTR(B.allowable_comment_code, 1, 4) AS allowable_comment_prefix,
            A.result_comment, B.mdro_yn, B.notify_yn, B.prompt_comment_yn, B.review_yn
        FROM
            rl_result_comment_code_lang_vw A
        JOIN
            rl_allowable_comment_code B
        ON
            A.result_comment_code = B.allowable_comment_code
        WHERE
            (:searchKeyword IS NULL OR :searchKeyword = '' OR
             B.allowable_comment_code = :searchKeyword OR A.result_comment = :searchKeyword)
            AND A.section_code = :sectionCode
            AND B.test_code = :testCode
            AND A.language_id = :languageId
        ORDER BY A.result_comment
    """, nativeQuery = true)
    List<Object[]> getResultComments(
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode,
            @Param("languageId") String languageId,
            @Param("searchKeyword") String searchKeyword);
}
