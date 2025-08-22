package com.order.repository;

import com.order.model.TestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * The interface Test code repository.
 */
@Repository
public interface TestCodeRepository extends JpaRepository<TestCode, Long> {

    /**
     * Find long description by test code and section string.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @return the string
     */
    @Query(value = "SELECT LONG_DESC FROM RL_TEST_CODE WHERE TEST_CODE = :testCode AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String findLongDescriptionByTestCodeAndSection(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

    /**
     * Find test long desc string.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @return the string
     */
    @Query( value = "  SELECT LONG_DESC" +
            "   FROM  RL_TEST_CODE " +
            "   WHERE TEST_CODE =  :testCode " +
            "   AND   SECTION_CODE = :sectionCode ", nativeQuery = true)
    String findTestLongDesc(
            @Param("testCode") String testCode,
            @Param("sectionCode") String sectionCode
    );

    @Query(value = "SELECT COALESCE(PROCESS_DATE_YN, 'N') FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
    String findProcessDateYnByTestCode(@Param("testCode") String testCode);

    @Query(value = "SELECT r.LONG_DESC FROM RL_TEST_CODE r WHERE r.TEST_CODE = :testCode AND r.SECTION_CODE = :sectionCode", nativeQuery = true)
    String findLongDescByTestCode(@Param("testCode") String testCode,
                                  @Param("sectionCode") String sectionCode);

    TestCode findByTestCode(String testCode);

    @Query(value = "SELECT LONG_DESC FROM RL_TEST_CODE WHERE TEST_CODE = :testCode AND SECTION_CODE = :sectionCode", nativeQuery = true)
    Optional<String> findLongDescByTestCodeAndSectionCode(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);
}
