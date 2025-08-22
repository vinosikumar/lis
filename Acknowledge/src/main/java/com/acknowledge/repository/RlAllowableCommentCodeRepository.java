package com.acknowledge.repository;

import com.acknowledge.model.RlAllowableCommentCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl allowable comment code repository.
 */
public interface RlAllowableCommentCodeRepository extends JpaRepository<RlAllowableCommentCode, String> {

    /**
     * Find allowable comment codes list.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the list
     */
    @Query(value = "SELECT ALLOWABLE_COMMENT_CODE,RESULT_COMMENT " +
            "            FROM RL_ALLOWABLE_COMMENT_CODE , RL_RESULT_COMMENT_CODE_LANG_VW " +
            "           WHERE TEST_CODE = :testCode " +
            "             AND ALLOWABLE_COMMENT_CODE = RESULT_COMMENT_CODE " +
            "             AND PROMPT_COMMENT_YN = 'Y' " +
            "             AND SECTION_CODE = :sectionCode AND LANGUAGE_ID= :languageId " +
            "", nativeQuery = true)
    List<Object[]> findAllowableCommentCodes(@Param("testCode")String testCode,
                                                           @Param("sectionCode")String sectionCode,
                                                           @Param("languageId")String languageId);
}