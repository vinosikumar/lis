package com.acknowledge.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;
/**
 * Entity class for RL_TEST_CODE table.
 */

@Entity
@Data
@RequiredArgsConstructor
@Table(name = "RL_TEST_CODE")
public class TestCode {

    @Id
    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "SEQ_NO")
    private Integer seqNo;

    @Column(name = "NUMERIC_RESULT_YN")
    private String numericResultYn;

    @Column(name = "TEST_UNITS")
    private String testUnits;

    @Column(name = "NO_OF_DECIMALS")
    private Integer noOfDecimals;

    @Column(name = "SIGNIFICANT_DIGIT")
    private Integer significantDigit;

    @Column(name = "TECH_REVIEW_YN")
    private String techReviewYn;

    @Column(name = "TECH_PATH_REVIEW_YN")
    private String techPathReviewYn;

    @Column(name = "LOW_VALUE_TECHNICIAN")
    private Integer lowValueTechnician;

    @Column(name = "HIGH_VALUE_TECHNICIAN")
    private Integer highValueTechnician;

    @Column(name = "COMMENT_REVIEW_YN")
    private String commentReviewYn;

    @Column(name = "COMMENT_PATH_REVIEW_YN")
    private String commentPathReviewYn;

    @Column(name = "DELTA_CHECK_YN")
    private String deltaCheckYn;

    @Column(name = "DELTA_PATH_REVIEW_YN")
    private String deltaPathReviewYn;

    @Column(name = "DELTA_PERCENTAGE")
    private Integer deltaPercentage;

    @Column(name = "QLTY_REVIEW_YN")
    private String qltyReviewYn;

    @Column(name = "QLTY_PATH_REVIEW_YN")
    private String qltyPathReviewYn;

    @Column(name = "QLTY_VALIDITY_PERIOD")
    private Integer qltyValidityPeriod;

    @Column(name = "QLTY_VAL_PERIOD_UNITS")
    private String qltyValPeriodUnits;

    @Column(name = "PATH_REVIEW_YN")
    private String pathReviewYn;

    @Column(name = "LOW_VALUE_NORMAL")
    private Integer lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Integer highValueNormal;

    @Column(name = "CRITICAL_RANGE_YN")
    private String criticalRangeYn;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Integer lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Integer highValueCritical;

    @Column(name = "AGE_SEX_RANGE_YN")
    private String ageSexRangeYn;

    @Column(name = "FUNCTION_YN")
    private String functionYn;

    @Column(name = "REF_RANGE_COMMENT")
    private String refRangeComment;

    @Column(name = "PROMPT_RESULT_YN")
    private String promptResultYn;

    @Column(name = "RESULT_NAME_TEXT")
    private String resultNameText;

    @Column(name = "ERROR_WARNING_FLAG")
    private String errorWarningFlag;

    @Column(name = "SPECIMEN_TYPE_CODE")
    private String specimenTypeCode;

    @Column(name = "TEXT_BLOCK_YN")
    private String textBlockYn;

    @Column(name = "REFERRED_TEST_YN")
    private String referredTestYn;

    @Column(name = "ESSENTIAL_YN")
    private String essentialYn;

    @Column(name = "SNOMED_YN")
    private String snomedYn;

    @Column(name = "CULTURE_TEST_YN")
    private String cultureTestYn;

    @Column(name = "INHIBIT_REPORT_YN")
    private String inhibitReportYn;

    @Column(name = "PRINT_NAME_YN")
    private String printNameYn;

    @Column(name = "VALIDATE_USER_ID_YN")
    private String validateUserIdYn;

    @Column(name = "PATIENT_MARKER_YN")
    private String patientMarkerYn;

    @Column(name = "STATISTICS_YN")
    private String statisticsYn;

    @Column(name = "WORK_UNITS")
    private Integer workUnits;

    @Column(name = "TEST_NOTES")
    private String testNotes;

    @Column(name = "RANGE_CHECK_YN")
    private String rangeCheckYn;

    @Column(name = "REVIEW_INDICATOR")
    private String reviewIndicator;

    @Column(name = "GROUP_TEST_YN")
    private String groupTestYn;

    @Column(name = "CONFIDENTIAL_YN")
    private String confidentialYn;

    @Column(name = "RESULT_COMMENT_REVIEW_YN")
    private String resultCommentReviewYn;

    @Column(name = "RESULT_COMMENT_PATH_REVIEW_YN")
    private String resultCommentPathReviewYn;

    @Column(name = "DELTA_VALIDITY_PERIOD")
    private Integer deltaValidityPeriod;

    @Column(name = "DELTA_VAL_PERIOD_UNITS")
    private String deltaValPeriodUnits;

    @Column(name = "DELTA_CHECK_TYPE")
    private String deltaCheckType;

    @Column(name = "SPECIMEN_REQD_YN")
    private String specimenReqdYn;

    @Column(name = "PHYSICIAN_LOW_VALUE")
    private Integer physicianLowValue;

    @Column(name = "PHYSICIAN_HIGH_VALUE")
    private Integer physicianHighValue;

    @Column(name = "INTERVAL_TEST_YN")
    private String intervalTestYn;

    @Column(name = "COST_UNITS")
    private Integer costUnits;

    @Column(name = "DEFAULT_NO_OF_SPECIMENS")
    private Integer defaultNoOfSpecimens;

    @Column(name = "WORK_UNIT_ADD_FACTOR")
    private Integer workUnitAddFactor;

    @Column(name = "COST_UNIT_ADD_FACTOR")
    private Integer costUnitAddFactor;

    @Column(name = "COST_CODE")
    private String costCode;

    @Column(name = "REFLEX_TEST_YN")
    private String reflexTestYn;

    @Column(name = "ANATOMY_SITE_YN")
    private String anatomySiteYn;

    @Column(name = "PROCESS_DATE_YN")
    private String processDateYn;

    @Column(name = "BATCH_DISP_RESULT_YN")
    private String batchDispResultYn;

    @Column(name = "DELTA_ORG_CHECK_YN")
    private String deltaOrgCheckYn;

    @Column(name = "DELTA_ORG_PATH_REVIEW_YN")
    private String deltaOrgPathReviewYn;

    @Column(name = "DELTA_ORG_VALIDITY_PERIOD")
    private Integer deltaOrgValidityPeriod;

    @Column(name = "DELTA_ORG_VAL_PERIOD_UNITS")
    private String deltaOrgValPeriodUnits;

    @Column(name = "DELTA_COMM_CHECK_YN")
    private String deltaCommCheckYn;

    @Column(name = "DELTA_COMM_PATH_REVIEW_YN")
    private String deltaCommPathReviewYn;

    @Column(name = "DELTA_COMM_VALIDITY_PERIOD")
    private Integer deltaCommValidityPeriod;

    @Column(name = "DELTA_COMM_VAL_PERIOD_UNITS")
    private String deltaCommValPeriodUnits;

    @Column(name = "ROUND_DECIMAL_YN")
    private String roundDecimalYn;


    @Column(name = "AVERAGE_TAT")
    private Integer averageTat;

    @Column(name = "VOLUME")
    private Integer volume;

    @Column(name = "AVERAGE_TAT_UNIT")
    private String averageTatUnit;

    @Column(name = "ALIQUOT_LABEL_YN")
    private String aliquotLabelYn;

    @Column(name = "SLIDE_LABEL_YN")
    private String slideLabelYn;

    @Column(name = "NO_OF_ALIQUOT_LABELS")
    private Integer noOfAliquotLabels;

    @Column(name = "NO_OF_SLIDE_LABELS")
    private Integer noOfSlideLabels;

    @Column(name = "SYSTEM_DEFINED_YN")
    private String systemDefinedYn;

    @Column(name = "SYSTEM_DEFINED_IND")
    private String systemDefinedInd;

    @Column(name = "DERIVE_RESULT_YN")
    private String deriveResultYn;

    @Column(name = "VOLUME_UNIT")
    private String volumeUnit;

    @Column(name = "SUSCEPTIBILITY_VALID_IND")
    private String susceptibilityValidInd;

    @Column(name = "SPEC_RULE_REVIEW_YN")
    private String specRuleReviewYn;

    @Column(name = "SPEC_RULE_PATH_REVIEW_YN")
    private String specRulePathReviewYn;

    @Column(name = "SPEC_RULE_COUNT")
    private Integer specRuleCount;

    @Column(name = "PROFILE_YN")
    private String profileYn;

    @Column(name = "OTHER_TEST_UNITS")
    private String otherTestUnits;

    @Column(name = "CONVERSION_FACTOR")
    private String conversionFactor;

    @Column(name = "CONVERSION_OPERATOR")
    private String conversionOperator;

    @Column(name = "TEST_TYPE_INDICATOR")
    private String testTypeIndicator;

    @Column(name = "PRELIMINARY_RELEASE_YN")
    private String preliminaryReleaseYn;

    @Column(name = "PRELIMINARY_RELEASE_IND")
    private String preliminaryReleaseInd;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "TEST_METHOD")
    private String testMethod;

    @Column(name = "NOTE_TYPE")
    private String noteType;

    @Column(name = "USE_EDITOR_FEATURE_YN")
    private String useEditorFeatureYn;

    @Column(name = "MEDIA_TYPE_YN")
    private String mediaTypeYn;

    @Column(name = "SUB_SECTION_CODE")
    private String subSectionCode;

    @Column(name = "NABL_YN")
    private String nablYn;
}
