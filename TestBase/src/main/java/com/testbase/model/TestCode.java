package com.testbase.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing RL_TEST_CODE table.
 * Stores details about tests, including their codes, descriptions, and statuses.
 */
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_TEST_CODE")
public class TestCode {

    @Id
    @Column(name = "TEST_CODE", nullable = false)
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
    private String numericResult;

    @Column(name = "TEST_UNITS")
    private String testUnits;

    @Column(name = "NO_OF_DECIMALS")
    private Integer noOfDecimals;

    @Column(name = "SIGNIFICANT_DIGIT")
    private Integer significantDigit;

    @Column(name = "TECH_REVIEW_YN")
    private String techReview;

    @Column(name = "TECH_PATH_REVIEW_YN")
    private String techPathReview;

    @Column(name = "LOW_VALUE_TECHNICIAN")
    private Double lowValueTechnician;

    @Column(name = "HIGH_VALUE_TECHNICIAN")
    private Double highValueTechnician;

    @Column(name = "COMMENT_REVIEW_YN")
    private String commentReview;

    @Column(name = "COMMENT_PATH_REVIEW_YN")
    private String commentPathReview;

    @Column(name = "DELTA_CHECK_YN")
    private String deltaCheck;

    @Column(name = "DELTA_PATH_REVIEW_YN")
    private String deltaPathReview;

    @Column(name = "DELTA_PERCENTAGE")
    private Double deltaPercentage;

    @Column(name = "QLTY_REVIEW_YN")
    private String qltyReview;

    @Column(name = "QLTY_PATH_REVIEW_YN")
    private String qltyPathReview;

    @Column(name = "QLTY_VALIDITY_PERIOD")
    private Integer qltyValidityPeriod;

    @Column(name = "QLTY_VAL_PERIOD_UNITS")
    private String qltyValPeriodUnits;

    @Column(name = "PATH_REVIEW_YN")
    private String pathReview;

    @Column(name = "LOW_VALUE_NORMAL")
    private Double lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Double highValueNormal;

    @Column(name = "CRITICAL_RANGE_YN")
    private String criticalRange;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Double lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Double highValueCritical;

    @Column(name = "AGE_SEX_RANGE_YN")
    private String ageSexRange;

    @Column(name = "FUNCTION_YN")
    private String function;

    @Column(name = "REF_RANGE_COMMENT")
    private String refRangeComment;

    @Column(name = "PROMPT_RESULT_YN")
    private String promptResult;

    @Column(name = "RESULT_NAME_TEXT")
    private String resultNameText;

    @Column(name = "ERROR_WARNING_FLAG")
    private String errorWarningFlag;

    @Column(name = "SPECIMEN_TYPE_CODE")
    private String specimenTypeCode;

    @Column(name = "TEXT_BLOCK_YN")
    private String textBlock;

    @Column(name = "REFERRED_TEST_YN")
    private String referredTest;

    @Column(name = "ESSENTIAL_YN")
    private String essential;

    @Column(name = "SNOMED_YN")
    private String snomed;

    @Column(name = "CULTURE_TEST_YN")
    private String cultureTest;

    @Column(name = "INHIBIT_REPORT_YN")
    private String inhibitReport;

    @Column(name = "PRINT_NAME_YN")
    private String printName;

    @Column(name = "VALIDATE_USER_ID_YN")
    private String validateUserId;

    @Column(name = "PATIENT_MARKER_YN")
    private String patientMarker;

    @Column(name = "STATISTICS_YN")
    private String statistics;

    @Column(name = "WORK_UNITS")
    private Integer workUnits;

    @Column(name = "TEST_NOTES")
    private String testNotes;

    @Column(name = "RANGE_CHECK_YN")
    private String rangeCheck;

    @Column(name = "REVIEW_INDICATOR")
    private String reviewIndicator;

    @Column(name = "GROUP_TEST_YN")
    private String groupTest;

    @Column(name = "CONFIDENTIAL_YN")
    private String confidential;

    @Column(name = "RESULT_COMMENT_REVIEW_YN")
    private String resultCommentReview;

    @Column(name = "RESULT_COMMENT_PATH_REVIEW_YN")
    private String resultCommentPathReview;

    @Column(name = "DELTA_VALIDITY_PERIOD")
    private Integer deltaValidityPeriod;

    @Column(name = "DELTA_VAL_PERIOD_UNITS")
    private String deltaValPeriodUnits;

    @Column(name = "DELTA_CHECK_TYPE")
    private String deltaCheckType;

    @Column(name = "SPECIMEN_REQD_YN")
    private String specimenReqd;

    @Column(name = "PHYSICIAN_LOW_VALUE")
    private Double physicianLowValue;

    @Column(name = "PHYSICIAN_HIGH_VALUE")
    private Double physicianHighValue;

    @Column(name = "INTERVAL_TEST_YN")
    private String intervalTest;

    @Column(name = "COST_UNITS")
    private Integer costUnits;

    @Column(name = "DEFAULT_NO_OF_SPECIMENS")
    private Integer defaultNoOfSpecimens;

    @Column(name = "WORK_UNIT_ADD_FACTOR")
    private Double workUnitAddFactor;

    @Column(name = "COST_UNIT_ADD_FACTOR")
    private Double costUnitAddFactor;

    @Column(name = "COST_CODE")
    private String costCode;

    @Column(name = "REFLEX_TEST_YN")
    private String reflexTest;

    @Column(name = "ANATOMY_SITE_YN")
    private String anatomySite;

    @Column(name = "PROCESS_DATE_YN")
    private String processDate;

    @Column(name = "BATCH_DISP_RESULT_YN")
    private String batchDispResult;

    @Column(name = "DELTA_ORG_CHECK_YN")
    private String deltaOrgCheck;

    @Column(name = "DELTA_ORG_PATH_REVIEW_YN")
    private String deltaOrgPathReview;

    @Column(name = "DELTA_ORG_VALIDITY_PERIOD")
    private Integer deltaOrgValidityPeriod;

    @Column(name = "DELTA_ORG_VAL_PERIOD_UNITS")
    private String deltaOrgValPeriodUnits;

    @Column(name = "DELTA_COMM_CHECK_YN")
    private String deltaCommCheck;

    @Column(name = "DELTA_COMM_PATH_REVIEW_YN")
    private String deltaCommPathReview;

    @Column(name = "DELTA_COMM_VALIDITY_PERIOD")
    private Integer deltaCommValidityPeriod;

    @Column(name = "DELTA_COMM_VAL_PERIOD_UNITS")
    private String deltaCommValPeriodUnits;

    @Column(name = "ROUND_DECIMAL_YN")
    private String roundDecimal;

    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "AVERAGE_TAT")
    private Double averageTat;

    @Column(name = "VOLUME")
    private Double volume;

    @Column(name = "AVERAGE_TAT_UNIT")
    private String averageTatUnit;

    @Column(name = "ALIQUOT_LABEL_YN")
    private String aliquotLabel;

    @Column(name = "SLIDE_LABEL_YN")
    private String slideLabel;

    @Column(name = "NO_OF_ALIQUOT_LABELS")
    private Integer noOfAliquotLabels;

    @Column(name = "NO_OF_SLIDE_LABELS")
    private Integer noOfSlideLabels;

    @Column(name = "SYSTEM_DEFINED_YN")
    private String systemDefined;

    @Column(name = "SYSTEM_DEFINED_IND")
    private String systemDefinedInd;

    @Column(name = "DERIVE_RESULT_YN")
    private String deriveResult;

    @Column(name = "VOLUME_UNIT")
    private String volumeUnit;

    @Column(name = "SUSCEPTIBILITY_VALID_IND")
    private String susceptibilityValidInd;

    @Column(name = "SPEC_RULE_REVIEW_YN")
    private String specRuleReview;

    @Column(name = "SPEC_RULE_PATH_REVIEW_YN")
    private String specRulePathReview;

    @Column(name = "SPEC_RULE_COUNT")
    private Integer specRuleCount;

    @Column(name = "PROFILE_YN")
    private String profile;

    @Column(name = "OTHER_TEST_UNITS")
    private String otherTestUnits;

    @Column(name = "CONVERSION_FACTOR")
    private String conversionFactor;

    @Column(name = "CONVERSION_OPERATOR")
    private String conversionOperator;

    @Column(name = "TEST_TYPE_INDICATOR")
    private String testTypeIndicator;

    @Column(name = "PRELIMINARY_RELEASE_YN")
    private String preliminaryRelease;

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
    private String useEditorFeature;

    @Column(name = "MEDIA_TYPE_YN")
    private String mediaType;

    @Column(name = "SUB_SECTION_CODE")
    private String subSectionCode;

    @Column(name = "NABL_YN")
    private String nabl;

}

