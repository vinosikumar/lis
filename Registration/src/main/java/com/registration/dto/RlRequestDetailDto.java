package com.registration.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@RequiredArgsConstructor
public class RlRequestDetailDto {
    private String operatingFacilityId;
    private Long specimenNo;
    private String patientId;
    private String testCode;
    private String groupTestYn;
    private Integer numTests;
    private Integer numEssential;
    private String resultStatus;
    private String printYn;
    private String numericResult;
    private String numericPrefix;
    private BigDecimal lineNo;
    private Integer orderLineNo;
    private String billedYn;
    private String toBeBilledYn;
    private Integer baseRate;
    private Integer additionalBillingFactor;
    private Integer discountPercent;
    private Integer effectiveCharge;
    private Integer grossCharge;
    private Integer discountValue;
    private Integer netCharge;
    private String billingServiceCode;
    private String performingPhysicianId;
    private String sectionCode;
    private String cancelledYn;
    private String cancelledReason;
    private String cancelCode;
    private String cancelRemarks;
    private String reflexType;
    private String referredTestYn;
    private String referredLabCode;
    private LocalDateTime dateSent;
    private LocalDateTime dateReceived;
    private String releasedById;
    private LocalDateTime releasedDate;
    private LocalDateTime resultPrintedDate;
    private LocalDateTime processDate;
    private String processedYn;
    private String orderTestYn;
    private String includeSuspendTestYn;
    private String parentReflexTest;
    private String billTestYn;
    private String reflexNonPerformTestYn;
    private String reflexSuspendTestYn;
    private String servicePanelIndicator;
    private String billReversedForCancelledTestYn;
    private String reasonCode;
    private String hideTestYn;
    private BigDecimal averageTat;
    private String reasonDescription;
    private LocalDateTime reasonDate;
    private String averageTatUnit;
    private LocalDateTime cancellationDateTime;
    private String cancelledById;
    private String testAttributeForOrder;
    private String procedureCodeScheme;
    private String procedureCodeResulted;
    private String alteredGroupYn;
    private String preliminaryReleaseYn;
    private String preliminaryReleaseIndicator;
    private String addedById;
    private String donorSpecimenYn;
    private String modifiedById;
    private LocalDateTime addedDate;
    private LocalDateTime modifiedDate;
    private String addedAtWorkstationNo;
    private String addedFacilityId;
    private String modifiedAtWorkstationNo;
    private String modifiedFacilityId;
    private String dataLifeCycleFlag;

}