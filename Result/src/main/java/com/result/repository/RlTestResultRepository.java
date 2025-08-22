package com.result.repository;

import com.result.dto.TestResultBySpecimenDTO;
import com.result.dto.TestResultCommentDTO;
import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlTestResult;

import java.util.Optional;

import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Repository for accessing RLTestResult entities.
 */
@Repository
public interface RlTestResultRepository extends CrudRepository<RlTestResult, Long> {

    @Query("SELECT r FROM RlTestResult r WHERE r.id.operatingFacilityId = :facilityId AND r.id.specimenNo = :specimenNo")
    RlTestResult getInvestigationResult(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);


    @Query("SELECT r FROM RlTestResult r WHERE r.id.testCode = :testCode AND r.id.specimenNo = :specimenNumber  AND (:groupTestCode IS NULL OR r.id.groupTestCode = :groupTestCode)")
    RlTestResult getTestDetailsForEyeIcon(@Param("testCode") String testCode,
                                          @Param("specimenNumber") String specimenNumber, @Param("groupTestCode") String groupTestCode);

    @Query(value = """
            SELECT COUNT(1)
            FROM RL_TEST_RESULT
            WHERE SPECIMEN_NO = :specimenNo
            AND OPERATING_FACILITY_ID = :facilityId
            AND TEST_CODE = :testCode
            """, nativeQuery = true)
	int countBySpecimenNoAndFacilityIdAndTestCode(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("testCode") String testCode);

    @Query(value = "SELECT count(*)  " +
            "       FROM RL_TEST_RESULT WHERE SPECIMEN_NO= :specimenNumber " +
            "       AND TEST_CODE IN (SELECT TEST_CODE FROM RL_TEST_CODE WHERE INHIBIT_REPORT_YN='Y') ",nativeQuery = true)
    Long getLInhibitCount(@Param("specimenNumber") String specimenNumber);

    @Query(value = " SELECT USERENV('SESSIONID'), TO_CHAR(SYSDATE,'DD/MM/YYYY')||' '|| :facilityId " +
            "      FROM DUAL ", nativeQuery = true)
    Object[] getSessionDetails(@Param("facilityId") String facilityId);



    @Query(value = "SELECT TECH_STATUS, DELTA_STATUS, QLTY_STATUS, CMNT_STATUS, RSLT_STATUS, RULE_STATUS, SPEC_RULE_STATUS, PATH_STATUS FROM RL_TEST_RESULT FETCH FIRST 1 ROWS ONLY", nativeQuery = true)
    List<Object[]> fetchTestResultStatuses();


    @Query(value = "SELECT TEST_CODE,SECTION_CODE FROM RL_TEST_RESULT " +
            "                    WHERE SPECIMEN_NO= :specimenNo " +
            "                    AND OPERATING_FACILITY_ID= :facilityId" +
            "                    AND NVL(CANCELLED_YN,'N')<>'Y' ", nativeQuery = true)
    List<Object[]> findBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo,
                                                 @Param("facilityId") String facilityId);


    @Modifying
    @Query(value = "UPDATE rl_test_result " +
            "SET proc_code_scheme = :termSetId, " +
            "    proc_code_resulted = :termCode " +
            "WHERE specimen_no = :specimenNo " +
            "AND operating_facility_id = :facilityId " +
            "AND test_code = :testCode " +
            "AND proc_code_scheme IS NULL " +
            "AND proc_code_resulted IS NULL",
            nativeQuery = true)
    void updateTestResultProcCode(@Param("termSetId") String termSetId,
                                 @Param("termCode") String termCode,
                                 @Param("specimenNo") String specimenNo,
                                 @Param("facilityId") String facilityId,
                                 @Param("testCode") String testCode);

    @Query("SELECT COALESCE(t.groupTestYn, 'N') FROM RlTestCode t WHERE t.testCode = :testCode")
    String findGroupTestYnByTestCode(String testCode);

    @Query("SELECT r FROM RlTestResult r WHERE r.id.testCode = :testCode AND r.id.specimenNo = :specimenNo AND r.id.patientId = :patientId And r.id.groupTestCode = :groupTestCode")
    RlTestResult getTestResultDetails(@Param("testCode") String testCode, @Param("specimenNo") Long specimenNumber, @Param("patientId") String patientId, @Param("groupTestCode") String groupTestCode);

    @Query("SELECT new com.result.dto.TestResultCommentDTO( " +
            "COALESCE(t.resultCommentCode1, '!'), " +
            "COALESCE(t.resultCommentCode2, '!'), " +
            "COALESCE(t.resultCommentCode3, '!'), " +
            "COALESCE(t.resultCommentCode4, '!')) " +
            "FROM RlTestResult t " +
            "WHERE t.id.specimenNo = :specimenNo " +
            "AND t.id.operatingFacilityId = :facilityId " +
            "AND t.id.testCode = :testCode")
    Optional<TestResultCommentDTO> findResultComments(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode);

    @Query("SELECT COUNT(tr) FROM RlTestResult tr " +
            "WHERE tr.id.patientId = :patientId " +
            "AND tr.id.specimenNo = :specimenNo " +
            "AND tr.id.operatingFacilityId = :facilityId " +
            "AND tr.id.testCode = :testCode")
    Long checkIfTestResultExists(@Param("patientId") String patientId,
                                   @Param("specimenNo") String specimenNo,
                                   @Param("facilityId") String facilityId,
                                   @Param("testCode") String testCode);

    @Query("SELECT new com.result.dto.TestResultBySpecimenDTO(r.numericResult, r.numericPrefix) " +
            "FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    TestResultBySpecimenDTO findTestResult(@Param("specimenNo") String specimenNo,
                                           @Param("facilityId") String facilityId,
                                           @Param("testCode") String testCode);

    @Query("SELECT COUNT(r) FROM RlTestResult r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId AND r.id.testCode = :testCode")
    int countBySpecimenNo(@Param("specimenNo") String specimenNo,
                                                   @Param("facilityId") String facilityId,
                                                   @Param("testCode") String testCode);




    @Query(value = "SELECT * FROM RL_TEST_RESULT " +
            "WHERE NVL(cancelled_yn, 'N') = 'N' " +
            "AND NVL(hide_test_yn, 'N') <> 'Y' " +
            "AND SPECIMEN_NO = :specimenNo " +
            "ORDER BY group_seq_no, group_test_code, test_seq_no, test_code ", nativeQuery = true)
    List<RlTestResult> findValidTestResults(@Param("specimenNo") Long specimenNo);

    @Query(value = "SELECT NUMERIC_RESULT , NUMERIC_PREFIX " +
            "FROM RL_TEST_RESULT " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND TEST_CODE = :testCode", nativeQuery = true)
    Object[] findTestByResult(@Param("specimenNo") String specimenNo,
                            @Param("facilityId") String facilityId,
                            @Param("testCode") String testCode);

    @Query("SELECT COUNT(r) " +
            "FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    Integer countTestResult(@Param("specimenNo") String specimenNo,
                         @Param("facilityId") String facilityId,
                         @Param("testCode") String testCode);

    
    @Query("SELECT r.status FROM RlTestResult r WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId AND r.id.testCode = :testCode")
     Optional<String> findStatusBySpecimenAndTestCode(@Param("specimenNo") Long specimenNo, 
                                                    @Param("facilityId") String facilityId, 
                                                    @Param("testCode") String testCode);
     
     @Query("""
             SELECT r.id.testCode    AS testCode,
                    r.sectionCode AS sectionCode
               FROM RlTestResult r
              WHERE r.id.specimenNo           = :specimenNo
                AND r.id.operatingFacilityId  = :facilityId
                AND COALESCE(r.cancelled,'N') <> 'Y'
             """)
         List<RlTestResult> findActiveResults(
             @Param("specimenNo") Long specimenNo,
             @Param("facilityId") String facilityId
         );

    @Query("SELECT r.id.testCode FROM RlTestResult r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId AND r.id.patientId = :patientId AND r.sectionCode = :sectionCode")
    List<String> findTestCodes(@Param("specimenNo") String specimenNo,
                               @Param("facilityId") String facilityId,
                               @Param("patientId") String patientId,
                               @Param("sectionCode") String sectionCode);

    @Query(value = """
            SELECT status 
            FROM RL_TEST_RESULT
            WHERE specimen_no = :specimenNo
            AND operating_facility_id = :facilityId
            AND test_code = :testCode
            """, nativeQuery = true)
    String findStatusBySpecimenAndFacilityAndTestCode(@Param("specimenNo") Long specimenNo,
                                                     @Param("facilityId") String facilityId,
                                                     @Param("testCode") String testCode);
    @Query(value = """
            SELECT COUNT(1) 
            FROM RL_TEST_RESULT
            WHERE SPECIMEN_NO = :specimenNo
            AND OPERATING_FACILITY_ID = :facilityId
            """, nativeQuery = true)
    Integer countBySpecimenNoAndFacility(@Param("specimenNo") Long specimenNo,
                                        @Param("facilityId") String facilityId);
    @Query(value = """
            SELECT TEST_CODE, SECTION_CODE 
            FROM RL_TEST_RESULT
            WHERE SPECIMEN_NO = :specimenNo
            AND OPERATING_FACILITY_ID = :facilityId
            AND NVL(CANCELLED_YN, 'N') <> 'Y'
            """, nativeQuery = true)
    List<Object[]> findTestCodeAndSectionCodeBySpecimenAndFacility(@Param("specimenNo") Long specimenNo,
                                                                  @Param("facilityId") String facilityId);
    @Query(value = """
            SELECT NVL(CONFIDENTIAL_YN, 'N') 
            FROM RL_TEST_CODE 
            WHERE TEST_CODE = :testCode
            AND SECTION_CODE = :sectionCode
            """, nativeQuery = true)
    String findConfidentialYnByTestCodeAndSectionCode(@Param("testCode") String testCode,
                                                     @Param("sectionCode") String sectionCode);

    @Query(value = "SELECT * FROM RL_TEST_RESULT rtr WHERE SPECIMEN_NO = :specimenNo  AND TEST_CODE = :testCode", nativeQuery = true)
    List<RlTestResult> getTestDetailsForComments(@Param("specimenNo") String specimenNo,
                                @Param("testCode") String testCode);

    @Query(value = "SELECT test_code FROM RL_TEST_RESULT WHERE specimen_no = :specimenNo AND operating_facility_id = :facilityId FOR UPDATE NOWAIT", nativeQuery = true)
    List<String> findAndLockWithNowait(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);
    @org.springframework.transaction.annotation.Transactional
    @Modifying
    @Query(value = "UPDATE RL_TEST_RESULT SET STATUS = :status WHERE SPECIMEN_NO = :specimenNo AND TEST_CODE = :testCode", nativeQuery = true)
    void updateStatus(@Param("specimenNo") String specimenNo, @Param("testCode") String testCode, @Param("status") String status);
    @Modifying
    @Query(value = "UPDATE RL_TEST_RESULT " +
            "SET NUMERIC_RESULT = :numericResult, " +
            "    STATUS = :status " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND TEST_CODE = :testCode",
            nativeQuery = true)
    void updateTestResultNumericAndStatus(@Param("numericResult") String numericResult,
                                          @Param("status") String status,
                                          @Param("specimenNo") String specimenNo,
                                          @Param("facilityId") String facilityId,
                                          @Param("testCode") String testCode);


    @Query(value = "SELECT COUNT(1) " +
            "FROM RL_TEST_RESULT " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND GROUP_TEST_CODE = :testCode " +
            "AND COALESCE(STATUS, 'O') = 'A'",
            nativeQuery = true)
    Integer countTestResultsWithStatusA(@Param("specimenNo") String specimenNo, @Param("testCode") String testCode, @Param("facilityId") String facilityId);


    /**
     * Finds lock details for a specific specimen in a facility.
     * Maps to the SELECT query in the CHECK_SPECIMEN_LOCK procedure.
     *
     * @param facilityId the facility ID
     * @param specimenNo the specimen number
     * @return an Optional containing the lock details if found
     */
    /**
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r.id.testCode FROM RlTestResult r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId")
    List<String> findTestCodesWithPessimisticLock(@Param("specimenNo") Long specimenNo,
                                                  @Param("facilityId") String facilityId); */

    @Query(value = "SELECT r.id.testCode FROM RlTestResult r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId FOR UPDATE OF r.status NOWAIT", nativeQuery = true)
    List<String> findTestCodesWithPessimisticLock(@Param("specimenNo") Long specimenNo,
                                                   @Param("facilityId") String facilityId);

    @Query(value = """
    SELECT STATUS
    FROM RL_TEST_RESULT rtr
    WHERE SPECIMEN_NO = :specimenNo
      AND TEST_CODE = :testCode
      AND (:groupTestCode IS NULL OR GROUP_TEST_CODE = :groupTestCode)
    """, nativeQuery = true)
    String getStatus(@Param("specimenNo") Long specimenNo,
                     @Param("testCode") String testCode,
                     @Param("groupTestCode") String groupTestCode);


    @org.springframework.transaction.annotation.Transactional
    @Modifying
    @Query(value = "UPDATE rl_test_result " +
            "SET test_method_code = :testMethodCode " +
            "WHERE specimen_no = :specimenNo " +
            "AND patient_id = :patientId " +
            "AND test_code = :testCode " +
            "AND operating_facility_id = :facilityId",
            nativeQuery = true)
    void updateTestMethodCode(@Param("specimenNo") Long specimenNo,
                              @Param("patientId") String patientId,
                              @Param("testCode") String testCode,
                              @Param("testMethodCode") String testMethodCode,
                              @Param("facilityId") String facilityId);


    @Transactional
    @Modifying
    @Query(value = "UPDATE RL_TEST_RESULT " +
            "SET numeric_result = :numericResult, " +
            "numeric_prefix = :numericPrefix, " +
            "RESULT_COMMENT_CODE1 = :resultCommentCode, " +
            "RESULT_COMMENT_DESC1 = :resultCommentDesc " +
            "WHERE specimen_no = :specimenNo " +
            "AND operating_facility_id = :facilityId " +
            "AND test_code = :testCode", nativeQuery = true)
    void updateNumericResultForValidate(@Param("numericResult") String numericResult,
                                        @Param("numericPrefix") String numericPrefix,
                                        @Param("specimenNo") Long specimenNo,
                                        @Param("facilityId") String facilityId,
                                        @Param("testCode") String testCode,
                                        @Param("resultCommentCode") String resultCommentCode,
                                        @Param("resultCommentDesc") String resultCommentDesc);



}