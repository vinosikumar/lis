package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_TEST_CODE_LANG_VW")
public class RLTestCodeLangVW {

    @Id
    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordby;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "GROUP_TEST_YN")
    private String groupTestYn;

    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "SYSTEM_DEFINED_YN")
    private String systemDefinedYn;

    @Column(name = "PROMPT_RESULT_YN")
    private String promptResultYn;

    @Column(name = "RESULT_NAME_TEXT")
    private String resultNameText;

    @Column(name = "ERROR_WARNING_FLAG")
    private String errorWarningFlag;

    @Column(name = "REFERRED_TEST_YN")
    private String referredTestYn;

    @Column(name = "SEQ_NO")
    private Integer seqNo;

    @Column(name = "SPECIMEN_TYPE_CODE")
    private String specimenTypeCode;

    @Column(name = "NUMERIC_RESULT_YN")
    private String numericResultYn;

    @Column(name = "PATIENT_MARKER_YN")
    private String patientMarkerYn;

    @Column(name = "NO_OF_DECIMALS")
    private Integer noOfDecimals;

    @Column(name = "SIGNIFICANT_DIGIT")
    private Integer significantDigit;

    @Column(name = "PHYSICIAN_LOW_VALUE")
    private BigDecimal physicianLowValue;

    @Column(name = "PHYSICIAN_HIGH_VALUE")
    private BigDecimal physicianHighValue;

    @Column(name = "AGE_SEX_RANGE_YN")
    private String ageSexRangeYn;

    @Column(name = "ROUND_DECIMAL_YN")
    private String roundDecimalYn;

    @Column(name = "TEST_UNITS")
    private String testUnits;

    @Column(name = "INHIBIT_REPORT_YN")
    private String inhibitReportYn;

    @Column(name = "PRINT_NAME_YN")
    private String printNameYn;

    @Column(name = "NO_OF_SLIDE_LABELS")
    private Integer noOfSlideLabels;

    @Column(name = "SLIDE_LABEL_YN")
    private String slideLabelYn;

    @Column(name = "NO_OF_ALIQUOT_LABELS")
    private Integer noOfAliquotLabels;

    @Column(name = "ALIQUOT_LABEL_YN")
    private String aliquotLabelYn;

    @Column(name = "SYSTEM_DEFINED_IND")
    private String systemDefinedInd;

    @Column(name = "INTERVAL_TEST_YN")
    private String intervalTestYn;

    @Column(name = "REFLEX_TEST_YN")
    private String reflexTestYn;

    @Column(name = "TEST_TYPE_INDICATOR")
    private String testTypeIndicator;

    @Column(name = "ESSENTIAL_YN")
    private String essentialYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "SUB_SECTION_CODE")
    private String subSectionCode;
}
