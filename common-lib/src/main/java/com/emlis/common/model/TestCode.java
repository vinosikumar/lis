package com.emlis.common.model;

import jakarta.persistence.*;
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
    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "SECTION_CODE", nullable = false, length = 1)
    private String sectionCode;

    @Column(name = "SEQ_NO")
    private Integer seqNo;

    @Column(name = "NUMERIC_RESULT_YN", length = 1)
    private String numericResult;

    @Column(name = "TEST_UNITS", length = 10)
    private String testUnits;

    @Column(name = "NO_OF_DECIMALS")
    private Integer noOfDecimals;

    @Column(name = "SIGNIFICANT_DIGIT")
    private Integer significantDigit;

    @Column(name = "TECH_REVIEW_YN", length = 1)
    private String techReview;

    @Column(name = "TECH_PATH_REVIEW_YN", length = 1)
    private String techPathReview;

    @Column(name = "LOW_VALUE_TECHNICIAN")
    private Long lowValueTechnician;

    @Column(name = "HIGH_VALUE_TECHNICIAN")
    private Long highValueTechnician;

    @Column(name = "COMMENT_REVIEW_YN", length = 1)
    private String commentReview;

    @Column(name = "COMMENT_PATH_REVIEW_YN", length = 1)
    private String commentPathReview;

    @Column(name = "DELTA_CHECK_YN", length = 1)
    private String deltaCheck;

    @Column(name = "DELTA_PATH_REVIEW_YN", length = 1)
    private String deltaPathReview;

    @Column(name = "DELTA_PERCENTAGE")
    private Long deltaPercentage;

    @Column(name = "QLTY_REVIEW_YN", length = 1)
    private String qltyReview;

    @Column(name = "QLTY_PATH_REVIEW_YN", length = 1)
    private String qltyPathReview;

    @Column(name = "QLTY_VALIDITY_PERIOD")
    private Integer qltyValidityPeriod;

    @Column(name = "QLTY_VAL_PERIOD_UNITS", length = 3)
    private String qltyValPeriodUnits;

    @Column(name = "PATH_REVIEW_YN", length = 1)
    private String pathReview;

    @Column(name = "LOW_VALUE_NORMAL")
    private Long lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Long highValueNormal;

    @Column(name = "CRITICAL_RANGE_YN", length = 1)
    private String criticalRange;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Long lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Long highValueCritical;

    @Column(name = "AGE_SEX_RANGE_YN", length = 1)
    private String ageSexRange;

    @Column(name = "FUNCTION_YN", length = 1)
    private String function;

    @Column(name = "REF_RANGE_COMMENT", length = 1000)
    private String refRangeComment;

    @Column(name = "PROMPT_RESULT_YN", length = 1)
    private String promptResult;

    @Column(name = "RESULT_NAME_TEXT", length = 10)
    private String resultNameText;

    @Column(name = "ERROR_WARNING_FLAG", length = 1)
    private String errorWarningFlag;

    @Column(name = "SPECIMEN_TYPE_CODE", length = 4)
    private String specimenTypeCode;

    @Column(name = "TEXT_BLOCK_YN", length = 1)
    private String textBlock;

    @Column(name = "REFERRED_TEST_YN", length = 1)
    private String referredTest;

    @Column(name = "ESSENTIAL_YN", length = 1)
    private String essential;

    @Column(name = "SNOMED_YN", length = 1)
    private String snomed;

    @Column(name = "CULTURE_TEST_YN", length = 1)
    private String cultureTest;

    @Column(name = "INHIBIT_REPORT_YN", length = 1)
    private String inhibitReport;

    @Column(name = "PRINT_NAME_YN", length = 1)
    private String printName;

    @Column(name = "VALIDATE_USER_ID_YN", length = 1)
    private String validateUserId;

    @Column(name = "PATIENT_MARKER_YN", length = 1)
    private String patientMarker;

    @Column(name = "STATISTICS_YN", length = 1)
    private String statistics;

    @Column(name = "WORK_UNITS")
    private Integer workUnits;

    @Column(name = "TEST_NOTES", length = 2000)
    private String testNotes;

    @Column(name = "RANGE_CHECK_YN", length = 1)
    private String rangeCheck;

    @Column(name = "REVIEW_INDICATOR", length = 1)
    private String reviewIndicator;

    @Column(name = "GROUP_TEST_YN", length = 1)
    private String groupTest;

    @Column(name = "CONFIDENTIAL_YN", length = 1)
    private String confidential;

    @Column(name = "RESULT_COMMENT_REVIEW_YN", length = 1)
    private String resultCommentReview;

    @Column(name = "RESULT_COMMENT_PATH_REVIEW_YN", length = 1)
    private String resultCommentPathReview;

    @Column(name = "DELTA_VALIDITY_PERIOD")
    private Integer deltaValidityPeriod;

    @Column(name = "DELTA_VAL_PERIOD_UNITS", length = 3)
    private String deltaValPeriodUnits;

    @Column(name = "DELTA_CHECK_TYPE", length = 1)
    private String deltaCheckType;

    @Column(name = "SPECIMEN_REQD_YN", length = 1)
    private String specimenReqd;

    @Column(name = "PHYSICIAN_LOW_VALUE")
    private Long physicianLowValue;

    @Column(name = "PHYSICIAN_HIGH_VALUE")
    private Long physicianHighValue;

    @Column(name = "INTERVAL_TEST_YN", length = 1)
    private String intervalTest;

    @Column(name = "COST_UNITS")
    private Long costUnits;

    @Column(name = "DEFAULT_NO_OF_SPECIMENS")
    private Integer defaultNoOfSpecimens;

    @Column(name = "WORK_UNIT_ADD_FACTOR")
    private Long workUnitAddFactor;

    @Column(name = "COST_UNIT_ADD_FACTOR")
    private Long costUnitAddFactor;

    @Column(name = "COST_CODE", length = 6)
    private String costCode;

    @Column(name = "REFLEX_TEST_YN", length = 1)
    private String reflexTest;

    @Column(name = "ANATOMY_SITE_YN", length = 1)
    private String anatomySite;

    @Column(name = "PROCESS_DATE_YN", length = 1)
    private String processDate;

    @Column(name = "BATCH_DISP_RESULT_YN", length = 1)
    private String batchDispResult;

    @Column(name = "DELTA_ORG_CHECK_YN", length = 1)
    private String deltaOrgCheck;

    @Column(name = "DELTA_ORG_PATH_REVIEW_YN", length = 1)
    private String deltaOrgPathReview;

    @Column(name = "DELTA_ORG_VALIDITY_PERIOD")
    private Integer deltaOrgValidityPeriod;

    @Column(name = "DELTA_ORG_VAL_PERIOD_UNITS", length = 3)
    private String deltaOrgValPeriodUnits;

    @Column(name = "DELTA_COMM_CHECK_YN", length = 1)
    private String deltaCommCheck;

    @Column(name = "DELTA_COMM_PATH_REVIEW_YN", length = 1)
    private String deltaCommPathReview;

    @Column(name = "DELTA_COMM_VALIDITY_PERIOD")
    private Integer deltaCommValidityPeriod;

    @Column(name = "DELTA_COMM_VAL_PERIOD_UNITS", length = 3)
    private String deltaCommValPeriodUnits;

    @Column(name = "ROUND_DECIMAL_YN", length = 1)
    private String roundDecimal;

    @Column(name = "ORDER_CATALOG_CODE", length = 20)
    private String orderCatalogCode;

    @Column(name = "AVERAGE_TAT")
    private Long averageTat;

    @Column(name = "VOLUME")
    private Long volume;

    @Column(name = "AVERAGE_TAT_UNIT", length = 4)
    private String averageTatUnit;

    @Column(name = "ALIQUOT_LABEL_YN", length = 1)
    private String aliquotLabel;

    @Column(name = "SLIDE_LABEL_YN", length = 1)
    private String slideLabel;

    @Column(name = "NO_OF_ALIQUOT_LABELS")
    private Integer noOfAliquotLabels;

    @Column(name = "NO_OF_SLIDE_LABELS")
    private Integer noOfSlideLabels;

    @Column(name = "SYSTEM_DEFINED_YN", length = 1)
    private String systemDefined;

    @Column(name = "SYSTEM_DEFINED_IND", length = 10)
    private String systemDefinedInd;

    @Column(name = "DERIVE_RESULT_YN", length = 1)
    private String deriveResult;

    @Column(name = "VOLUME_UNIT", length = 4)
    private String volumeUnit;

    @Column(name = "SUSCEPTIBILITY_VALID_IND", length = 2)
    private String susceptibilityValidInd;

    @Column(name = "SPEC_RULE_REVIEW_YN", length = 1)
    private String specRuleReview;

    @Column(name = "SPEC_RULE_PATH_REVIEW_YN", length = 1)
    private String specRulePathReview;

    @Column(name = "SPEC_RULE_COUNT")
    private Integer specRuleCount;

    @Column(name = "PROFILE_YN", length = 1)
    private String profile;

    @Column(name = "OTHER_TEST_UNITS", length = 10)
    private String otherTestUnits;

    @Column(name = "CONVERSION_FACTOR", length = 10)
    private String conversionFactor;

    @Column(name = "CONVERSION_OPERATOR", length = 1)
    private String conversionOperator;

    @Column(name = "TEST_TYPE_INDICATOR", length = 2)
    private String testTypeIndicator;

    @Column(name = "PRELIMINARY_RELEASE_YN", length = 1)
    private String preliminaryRelease;

    @Column(name = "PRELIMINARY_RELEASE_IND", length = 2)
    private String preliminaryReleaseInd;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "TEST_METHOD", length = 50)
    private String testMethod;

    @Column(name = "NOTE_TYPE", length = 6)
    private String noteType;

    @Column(name = "USE_EDITOR_FEATURE_YN", length = 1)
    private String useEditorFeature;

    @Column(name = "MEDIA_TYPE_YN", length = 1)
    private String mediaType;

    @Column(name = "SUB_SECTION_CODE", length = 2)
    private String subSectionCode;

    @Column(name = "NABL_YN", length = 1)
    private String nabl;

    @Column(name = "TEMPLATE_CODE", length = 10)
    private String templateCode;

}

