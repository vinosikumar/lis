package com.acknowledge.repository;


import com.acknowledge.model.TestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


/**
 * Repository interface for managing TestCode entities.
 * Extends JpaRepository to provide CRUD operations and custom query methods.
 */
@Repository
public interface TestCodeRepository extends JpaRepository<TestCode, Long> {

    /**
     * Retrieves the long description from the RL_TEST_CODE table based on the provided test code and section code.
     *
     * @param testCode    the unique identifier for the test
     * @param sectionCode the unique identifier for the section
     * @return the long description associated with the specified test code and section code, or null if no match is found
     */
    @Query(value = "SELECT LONG_DESC FROM RL_TEST_CODE WHERE TEST_CODE = :testCode AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String findLongDescriptionByTestCodeAndSection(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

    /**
     * Find test codes by group test code list.
     *
     * @param groupTestCode the group test code
     * @return the list
     */
    @Query("SELECT a.testCode " +
            "FROM TestCode a " +
            "JOIN RlGroupTestDetail b ON b.testCode = a.testCode " +
            "WHERE b.groupTestCode = :testCode " +
            "AND COALESCE(a.intervalTestYn, 'N') = 'Y' " +
            "ORDER BY a.testCode")
    List<String> findTestCodesByGroupTestCode(@Param("testCode") String groupTestCode);

    /**
     * Gets test descriptions.
     *
     * @param testCode the test code
     * @return the test descriptions
     */
    @Query(value =  "SELECT * " +
            "    FROM RL_TEST_CODE " +
            "  WHERE TEST_CODE =  :testCode", nativeQuery = true)
    Optional<TestCode> getTestDescriptions(@Param("testCode") String testCode);

    /**
     * Gets sequence number.
     *
     * @param testCode the test code
     * @return the sequence number
     */
    @Query(value = "SELECT SEQ_NO AS GRP_SEQ_NO FROM RL_TEST_CODE WHERE " +
            "                 TEST_CODE = :testCode ", nativeQuery = true)
    Integer getSequenceNumber(@Param("testCode") String testCode);

    /**
     * Find tests by group test code list.
     *
     * @param groupTestCode the group test code
     * @return the list
     */
    @Query("SELECT t " +
            "FROM TestCode t " +
            "WHERE t.testCode IN " +
            "      (SELECT g.testCode FROM RlGroupTestDetail g WHERE g.groupTestCode = :groupTestCode)")
    List<TestCode> findTestsByGroupTestCode(@Param("groupTestCode") String groupTestCode);

    /**
     * Gets subsection code.
     *
     * @param sectionCode the section code
     * @param testCode    the test code
     * @return the sub section code
     */
    @Query(value = " SELECT SUB_SECTION_CODE " +
            "FROM RL_TEST_CODE " +
            "WHERE TEST_CODE = :testCode " +
            "AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String getSubSectionCode(@Param("sectionCode") String sectionCode,
                             @Param("testCode")String testCode);

    /**
     * Gets text block yn.
     *
     * @param testCode the test code
     * @return the text block yn
     */
    @Query(value = "    SELECT NVL(A.text_block_yn , 'N'), NVL(A.snomed_yn , 'N') " +
            "    FROM   rl_test_code A " +
            "    WHERE  A.test_code = :testCode", nativeQuery = true)

    Optional<Object[]> getTextBlockYN(@Param("testCode") String testCode);

}