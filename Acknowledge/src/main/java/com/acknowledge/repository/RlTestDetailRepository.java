package com.acknowledge.repository;

import com.acknowledge.dto.RlTestDetailDTO;
import com.acknowledge.model.RlGroupTestDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl test detail repository.
 */
public interface RlTestDetailRepository extends JpaRepository<RlGroupTestDetail, String> {
    /**
     * Find test details by group test code and language id list.
     *
     * @param groupTestCode the group test code
     * @param languageId    the language id
     * @return the list
     */
    @Query(value = "SELECT A.TEST_CODE,B.PROMPT_RESULT_YN,B.RESULT_NAME_TEXT, " +
            "                       B.ERROR_WARNING_FLAG " +
            "                  FROM RL_GROUP_TEST_DETAIL A, " +
            "                       RL_TEST_CODE_LANG_VW B " +
            "                 WHERE A.GROUP_TEST_CODE = :groupTestCode " +
            "                   AND A.TEST_CODE = B.TEST_CODE AND LANGUAGE_ID= :languageId " +
            "              ORDER BY B.SEQ_NO", nativeQuery = true)
    List<RlTestDetailDTO> findTestDetailsByGroupTestCodeAndLanguageId(
            @Param("groupTestCode") String groupTestCode,
            @Param("languageId") String languageId
    );
}