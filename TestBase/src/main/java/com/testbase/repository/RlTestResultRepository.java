package com.testbase.repository;

import com.testbase.dto.CheckResultCommentDTO;
import com.testbase.dto.RlTestResultDTO;
import org.springframework.data.domain.Sort;
import com.testbase.model.compositeKey.RLTestResultId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.testbase.model.RlTestResult;

import java.util.List;

import java.util.List;

import java.util.List;

/**
 * Repository for accessing RLTestResult entities.
 */
@Repository
public interface RlTestResultRepository extends CrudRepository<RlTestResult, RLTestResultId> {

    @Query("SELECT r FROM RlTestResult r WHERE r.id.operatingFacilityId = :facilityId AND r.id.specimenNo = :specimenNo")
    RlTestResult getInvestigationResult(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);


    @Query("SELECT r FROM RlTestResult r WHERE r.id.testCode = :testCode AND r.id.specimenNo = :specimenNumber AND r.id.groupTestCode = :groupTestCode")
    RlTestResult getTestDetailsForEyeIcon(@Param("testCode") String testCode,
                                          @Param("specimenNumber") String specimenNumber,
                                          @Param("groupTestCode") String groupTestCode);

    @Query(value = "SELECT physician_low_value, " +
            "                                physician_high_value " +
            "                    FROM RL_TEST_CODE " +
            "                    WHERE test_code = :testCode ", nativeQuery = true)
    Object[] getAgeRange(@Param("testCode")String testCode);

    @Query("SELECT rtr " +
            "FROM RlTestResult rtr " +
            "WHERE rtr.id.specimenNo = :specimenNo " +
            "AND rtr.id.operatingFacilityId = :facilityId " +
            "AND COALESCE(rtr.cancelled, 'N') = 'N' " +
            "AND COALESCE(rtr.hideTest, 'N') = 'N' " +
            "ORDER BY rtr.groupSeqNo, rtr.id.groupTestCode, rtr.testSeqNo, rtr.id.testCode")
    List<RlTestResult> getPreviousResult(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

    @Query("SELECT rtr " +
            "FROM RlTestResult rtr " +
            "WHERE rtr.id.specimenNo = :specimenNo " +
            "AND rtr.id.operatingFacilityId = :facilityId " +
            "AND rtr.id.patientId = :patientId " +
            "AND COALESCE(rtr.cancelled, 'N') = 'N' " +
            "AND COALESCE(rtr.hideTest, 'N') = 'N' " +
            "ORDER BY rtr.groupSeqNo, rtr.testSeqNo")
    List<RlTestResult> getTestResultDetails(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId, @Param("facilityId") String facilityId);

    @Query(value = """
        SELECT B.NUMERIC_PREFIX,
               B.NUMERIC_RESULT,
               A.ORDERED_FACILITY_ID,
               A.SPECIMEN_NO,
               A.SPEC_REGD_DATE_TIME
        FROM RL_REQUEST_HEADER A, RL_TEST_RESULT B
        WHERE A.specimen_no = B.specimen_no 
          AND A.operating_facility_id = B.operating_facility_id 
          AND B.test_code = :testCode 
          AND A.patient_id = B.patient_id 
          AND A.patient_id = :patientId 
          AND NVL(B.cancelled_yn, 'N') <> 'Y' 
          AND NVL(B.status, 'O') IN ('R', 'P') 
          AND B.group_test_code IN (
              SELECT test_code
              FROM RL_REQUEST_DETAIL 
              WHERE patient_id = :patientId 
                AND specimen_no = A.specimen_no 
                AND NVL(result_status, 'O') IN ('R', 'P') 
                AND NVL(cancelled_yn, 'N') <> 'Y'
          ) ORDER BY A.SPEC_REGD_DATE_TIME DESC
        """, nativeQuery = true)
    List<Object[]> fetchListOfPastNumericResults(@Param("patientId") String patientId, @Param("testCode") String testCode);

    @Query("SELECT r FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.patientId = :patientId " +
            "AND r.id.operatingFacilityId = :facilityId")
    List<RlTestResult> findPreviousTestResults(@Param("specimenNo") String specimenNo,
                                               @Param("patientId") String patientId,
                                               @Param("facilityId") String facilityId,
                                               Sort sort);

    @Query("SELECT r FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.patientId = :patientId " +
            "AND r.id.operatingFacilityId = :facilityId " +
    		"AND r.id.testCode = :testCode")
    List<RlTestResult> findPreviousTestResultCommentByTestCode(@Param("specimenNo") String specimenNo,
                                               @Param("patientId") String patientId,
                                               @Param("facilityId") String facilityId,
                                               Sort sort,
                                               @Param("testCode") String testCode);

    // getAgeRangeForReporting *1
    @Query(value = """
    SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, low_value_normal),
           NVL(PHYSICIAN_AGE_HIGH_VALUE, high_value_normal)
    FROM RL_AGE_SEX_RANGE
    WHERE TEST_CODE = :testCode
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Object[] currentApplicationTestRange(@Param("testCode") String testCode,
                                         @Param("sex") String sex,
                                         @Param("age") String age);

    // getTestUnitDesc *2
    @Query(value = """
    SELECT test_units, long_desc
    FROM RL_TEST_CODE_LANG_VW
    WHERE test_code = :testCode
          AND LANGUAGE_ID = :languageId
    """, nativeQuery = true)
    Object[] getTestUnitsDescription(@Param("testCode") String testCode,
                                     @Param("languageId") String languageId);

    // get_test_unit_desc *3
    @Query(value = """
    SELECT SHORT_DESC
    FROM SY_UOM_LANG_VW
    WHERE UOM_CODE = :testUnits
          AND LANGUAGE_ID = :languageId
    """, nativeQuery = true)
    String getShortDesc(@Param("testUnits") String testUnits,
                        @Param("languageId") String languageId);

    // getRangeValue *4
    @Query(value = """
    SELECT NVL(physician_low_value, low_value_normal) AS low_value, 
           NVL(physician_high_value, high_value_normal) AS high_value
    FROM RL_TEST_CODE
    WHERE test_code = :testCode
    """, nativeQuery = true)
    Object[] getRangeValue(@Param("testCode") String testCode);

    // unit description *5
    @Query(value = """
    SELECT test_units, long_desc
    FROM RL_TEST_CODE_LANG_VW
    WHERE test_code = :testCode
          AND LANGUAGE_ID = :languageId
    """, nativeQuery = true)
    Object[] getUnitsDescription(@Param("testCode") String testCode,
                                 @Param("languageId") String languageId);

    // getReportingTestRange *6
    @Query(value = """
    SELECT NVL(physician_low_value, low_value_normal) AS low_value,
           NVL(physician_high_value, high_value_normal) AS high_value
    FROM RL_TEST_CODE
    WHERE Test_Code = :testCode
    """, nativeQuery = true)
    Object[] reportingTestRange(@Param("testCode") String testCode);

    @Query("SELECT r FROM RlTestResult r WHERE r.id.testCode = :testCode")
    RlTestResult getTestResultTestCode(@Param("testCode") String testCode);

    @Query("SELECT r.numericResult FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    String checkNumericResult(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("testCode") String testCode);

    @Query("SELECT new com.testbase.dto.CheckResultCommentDTO(r.resultCommentCode1, r.resultCommentCode2, " +
            "r.resultCommentCode3, r.resultCommentCode4) " +
            "FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    CheckResultCommentDTO findTestResultComments(
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode);

    @Query("SELECT new com.testbase.dto.RlTestResultDTO( " +
            "t.id.operatingFacilityId, t.id.specimenNo, t.id.patientId, t.id.groupTestCode, t.id.testCode, " +
            "t.sectionCode, t.groupSeqNo, t.testSeqNo, t.deltaFail, t.numericPrefix, " +
            "t.numericResult, t.resultCommentCode1, t.resultCommentDesc1, t.resultCommentCode2, t.resultCommentDesc2, " +
            "t.resultCommentCode3, t.resultCommentDesc3, t.resultCommentCode4, t.resultCommentDesc4, " +
            "t.testUnits, t.ageRangeLow, t.ageRangeHigh, t.testRefRangeComment, t.status, t.techStatus, " +
            "t.deltaStatus, t.qltyStatus, t.cmntStatus, t.pathStatus, t.rsltStatus, t.cancelled, " +
            "t.hideResultComments, t.ruleStatus, t.rulePathReviewType, t.releasedById, t.reviewedById, " +
            "t.releasedDate, t.pinCode, t.reviewedDate, t.techReviewedBy, t.techReviewedDate, " +
            "t.techPinCode, t.abnormalReviewedBy, t.abnormalReviewedDate, t.abnormalPinCode, " +
            "t.normalReviewedBy, t.normalReviewedDate, t.normalPinCode, t.worklistName, " +
            "t.worklistDate, t.worklistNo, t.addToWorklist, t.addWorkCount, t.highLowInd, " +
            "t.instrumentCode, t.systemDefined, t.hideTest, t.modifyLogSeqNo, t.modified, " +
            "t.deltaFailVariation, t.ruleCode, t.numericResultHide, t.markedTechStatus, t.markedPathStatus, " +
            "t.reviewMarkedUserId, t.reviewMarkedDate, t.reflexBeforeRelease, t.reflexMarkedUserId, " +
            "t.reflexMarkedDate, t.specRuleStatus, t.resultReleaseTypeInd, t.procCodeScheme, " +
            "t.procCodeResulted, t.preliminaryRelease, t.preliminaryReleaseInd, t.reRunCount, " +
            "t.lowValueCritical, t.addedById, t.highValueCritical, t.modifiedById, t.criticalValue, " +
            "t.addedDate, t.donorSpecimen, t.modifiedDate, t.addedAtWsNo, t.addedFacilityId, " +
            "t.modifiedAtWsNo, t.modifiedFacilityId, t.testMethodCode, t.subSectionCode, " +
            "t.subSectionCodeInd, t.dataLifeCycleFlag ) " +
            "FROM RlTestResult t " +
            "JOIN RequestHeader rh ON t.id.specimenNo = rh.id.specimenNo AND t.id.patientId = rh.patientId AND t.id.operatingFacilityId = rh.id.operatingFacilityId "  +
            "WHERE t.id.specimenNo = :specimenNo " +
            "AND t.id.operatingFacilityId = :facilityId " +
            "AND COALESCE(t.cancelled, 'N') = 'N' " +
            "AND COALESCE(t.hideTest, 'N') = 'N' " +
            "ORDER BY t.groupSeqNo, t.id.groupTestCode, t.testSeqNo, t.id.testCode")
    List<RlTestResultDTO> findTestResultsBySpecimenNoAndFacilityId(
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId);



    @Query(value = "SELECT * FROM RL_TEST_RESULT " +
            "WHERE NVL(cancelled_yn, 'N') = 'N' " +
            "AND NVL(hide_test_yn, 'N') <> 'Y' " +
            "AND SPECIMEN_NO = :specimenNo " +
            "ORDER BY group_seq_no, group_test_code, test_seq_no, test_code ", nativeQuery = true)
    List<RlTestResult> findValidTestResults(@Param("specimenNo") Long specimenNo);

    @Query(value = " SELECT COUNT(1) " +
            "                        FROM RL_TEST_RESULT" +
            "                        WHERE specimen_no = :specimenNumber " +
            "                        AND test_code = :bloodGroup" +
            "                        AND operating_facility_id = :facilityId" +
            "                        AND NVL(cancelled_yn, 'N') <> 'Y' ", nativeQuery = true)
    int getCountForTestDetails(@Param("specimenNumber") String specimenNumber,
                               @Param("bloodGroup") String bloodGroup,
                               @Param("facilityId") String facilityId);

}

