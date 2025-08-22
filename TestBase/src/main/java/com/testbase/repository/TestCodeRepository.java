package com.testbase.repository;

import com.testbase.dto.TestCodeDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.model.TestCode;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
/**
 * Repository for RL_TEST_CODE.
 */
@Repository
public interface TestCodeRepository extends JpaRepository<TestCode, String> {

    TestCode findByTestCode(String testCode);

    @Query("SELECT t.specimenReqd FROM TestCode t WHERE t.testCode IN :testCodes AND t.sectionCode = :sectionCode")
    List<String> findSpecimenRequiredByTestCodeAndSectionCode(@Param("testCodes") List<String> testCodes,
                                                              @Param("sectionCode") String sectionCode);

    @Query("SELECT new com.testbase.dto.TestCodeDTO(t.testCode, t.function, t.deriveResult) FROM TestCode t WHERE t.testCode = :testCode")
    TestCodeDTO getFunctionYnForTestCode(@Param("testCode") String testCode);

    @Query("""
            SELECT new com.testbase.dto.TestCodeDescriptionDTO( 
                     COALESCE(t.numericResult, 'N'),
                     COALESCE(t.rangeCheck, 'N'),
                     COALESCE(t.ageSexRange, 'N'),
                     COALESCE(t.noOfDecimals, 0),
                     COALESCE(t.cultureTest, 'N'),
                     COALESCE(t.significantDigit, 0),
                     COALESCE(t.essential, 'N'),
                     t.lowValueNormal,
                     t.highValueNormal,
                     t.reviewIndicator,
                     COALESCE(t.deltaCheck, 'N'),
                     COALESCE(t.deltaPercentage, 0),
                     COALESCE(t.deltaValidityPeriod, 0),
                     t.deltaValPeriodUnits,
                     t.deltaCheckType,
                     COALESCE(t.deltaOrgCheck, 'N'),
                     COALESCE(t.deltaOrgPathReview, 'N'),
                     COALESCE(t.deltaOrgValidityPeriod, 0),
                     t.deltaOrgValPeriodUnits,
                     COALESCE(t.deltaCommCheck, 'N'),
                     COALESCE(t.deltaCommPathReview, 'N'),
                     COALESCE(t.deltaCommValidityPeriod, 0),
                     t.deltaCommValPeriodUnits,
                     COALESCE(t.statistics, 'N'),
                     COALESCE(t.textBlock, 'N'),
                     COALESCE(t.snomed, 'N'),
                     COALESCE(t.referredTest, 'N'),
                     COALESCE(t.patientMarker, 'N'),
                     COALESCE(t.groupTest, 'N'),
                     COALESCE(t.validateUserId, 'N'),
                     COALESCE(t.techReview, 'N'),
                     t.lowValueTechnician,
                     t.highValueTechnician,
                     COALESCE(t.commentReview, 'N'),
                     COALESCE(t.qltyReview, 'N'),
                     COALESCE(t.qltyValidityPeriod, 0),
                     t.qltyValPeriodUnits,
                     t.pathReview,
                     COALESCE(t.function, 'N'),
                     COALESCE(t.resultCommentReview, 'N'),
                     COALESCE(t.resultCommentPathReview, 'N'),
                     t.testUnits,
                     t.refRangeComment,
                     COALESCE(t.roundDecimal, 'N'),
                     t.longDesc,
                     COALESCE(t.deriveResult, 'N'),
                     t.physicianLowValue,
                     t.physicianHighValue,
                     COALESCE(t.susceptibilityValidInd, 'MA'),
                     COALESCE(t.inhibitReport, 'N'),
                     COALESCE(t.printName, 'N'),
                     COALESCE(t.specRuleReview, 'N'),
                     COALESCE(t.specRulePathReview, 'N'),
                     COALESCE(t.specRuleCount, 0),
                     COALESCE(t.preliminaryRelease, 'N'),
                     t.preliminaryReleaseInd,
                     COALESCE(t.testTypeIndicator, 'N'),
                     COALESCE(t.criticalRange, 'N'),
                     t.lowValueCritical,
                     t.highValueCritical,
                     t.useEditorFeature,
                     t.noteType,
                     t.confidential,
                     t.deltaPathReview,
                     t.techPathReview,
                     t.qltyPathReview,
                     t.commentPathReview
                )
            FROM TestCode t
            WHERE t.testCode = :testCode
            """)
    TestCodeDescriptionDTO getTestCodeDesc(@Param("testCode") String testCode);


    @Query(value = "SELECT COALESCE(PROCESS_DATE_YN, 'N') FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
    String findProcessDateYnByTestCode(@Param("testCode") String testCode);

}

