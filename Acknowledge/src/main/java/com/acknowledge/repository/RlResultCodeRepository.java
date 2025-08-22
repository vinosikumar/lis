package com.acknowledge.repository;

import com.acknowledge.model.RlResultTextCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl result code repository.
 */
public interface RlResultCodeRepository extends JpaRepository<RlResultTextCode, String> {

    /**
     * Find rl result text code by test code and section code list.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @return the list
     */
    @Query(value = " SELECT A.* " +
            "         FROM   rl_result_text_code A, rl_prompt_result_text B " +
            "         WHERE  B.test_code = :testCode " +
            "         AND    A.section_code = :sectionCode " +
            "         AND    A.result_text_code = B.result_text_code " +
            "         ORDER BY B.serial_no ", nativeQuery = true)
    List<RlResultTextCode> findRlResultTextCodeByTestCodeAndSectionCode(@Param("testCode") String testCode,
                                                                        @Param("sectionCode") String sectionCode);

}