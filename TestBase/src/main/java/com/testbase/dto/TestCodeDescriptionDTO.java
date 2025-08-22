package com.testbase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodeDescriptionDTO {

    private String numericResult;
    private String rangeCheck;
    private String ageSexRange;
    private Integer noOfDecimals;
    private String cultureTest;
    private Integer significantDigit;
    private String essential;
    private Double lowValueNormal;
    private Double highValueNormal;
    private String reviewIndicator;
    private String deltaCheck;
    private Double deltaPercentage;
    private Integer deltaValidityPeriod;
    private String deltaValPeriodUnits;
    private String deltaCheckType;
    private String deltaOrgCheck;
    private String deltaOrgPathReview;
    private Integer deltaOrgValidityPeriod;
    private String deltaOrgValPeriodUnits;
    private String deltaCommCheck;
    private String deltaCommPathReview;
    private Integer deltaCommValidityPeriod;
    private String deltaCommValPeriodUnits;
    private String statistics;
    private String textBlock;
    private String snomed;
    private String referredTest;
    private String patientMarker;
    private String groupTest;
    private String validateUserId;
    private String techReview;
    private Double lowValueTechnician;
    private Double highValueTechnician;
    private String commentReview;
    private String qltyReview;
    private Integer qltyValidityPeriod;
    private String qltyValPeriodUnits;
    private String pathReview;
    private String function;
    private String resultCommentReview;
    private String resultCommentPathReview;
    private String testUnits;
    private String refRangeComment;
    private String roundDecimal;
    private String longDesc;
    private String deriveResult;
    private Double physicianLowValue;
    private Double physicianHighValue;
    private String susceptibilityValidInd;
    private String inhibitReport;
    private String printName;
    private String specRuleReview;
    private String specRulePathReview;
    private Integer specRuleCount;
    private String preliminaryRelease;
    private String preliminaryReleaseInd;
    private String testTypeIndicator;
    private String criticalRange;
    private Double lowValueCritical;
    private Double highValueCritical;
    private String useEditorFeature;
    private String noteType;
    private String confidential;

    private String deltaPathReview;
    private String techPathReview;
    private String qltyPathReview;
    private String commentPathReview;
}