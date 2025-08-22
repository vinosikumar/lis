package com.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class RLTestCodeLangVWDTO {
    private String testCode;
    private String languageId;
    private Integer ordby;
    private String longDesc;
    private String shortDesc;
    private String sectionCode;
    private String groupTestYn;
    private String orderCatalogCode;
    private String systemDefinedYn;
    private String promptResultYn;
    private String resultNameText;
    private String errorWarningFlag;
    private String referredTestYn;
    private Integer seqNo;
    private String specimenTypeCode;
    private String numericResultYn;
    private String patientMarkerYn;
    private Integer noOfDecimals;
    private Integer significantDigit;
    private BigDecimal physicianLowValue;
    private BigDecimal physicianHighValue;
    private String ageSexRangeYn;
    private String roundDecimalYn;
    private String testUnits;
    private String inhibitReportYn;
    private String printNameYn;
    private Integer noOfSlideLabels;
    private String slideLabelYn;
    private Integer noOfAliquotLabels;
    private String aliquotLabelYn;
    private String systemDefinedInd;
    private String intervalTestYn;
    private String reflexTestYn;
    private String testTypeIndicator;
    private String essentialYn;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String status;
    private String subSectionCode;
}
