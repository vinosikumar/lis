package com.testbase.model;

import com.testbase.model.compositeKey.RlRequestDetailId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "RL_REQUEST_DETAIL")
@AllArgsConstructor
@NoArgsConstructor
public class RlRequestDetail {

    @EmbeddedId
    private RlRequestDetailId id;

    @Column(name = "GROUP_TEST_YN", length = 1)
    private String groupTestYn;

    @Column(name = "NUM_TESTS", precision = 22)
    private Integer numTests;

    @Column(name = "NUM_ESSENTIAL", precision = 22)
    private Integer numEssential;

    @Column(name = "RESULT_STATUS", length = 1)
    private String resultStatus;

    @Column(name = "PRINT_YN", length = 1)
    private String printYn;

    @Column(name = "NUMERIC_RESULT", length = 15)
    private String numericResult;

    @Column(name = "NUMERIC_PREFIX", length = 1)
    private String numericPrefix;

    @Column(name = "LINE_NO", precision = 22)
    private Integer lineNo;

    @Column(name = "ORDER_LINE_NO", precision = 22)
    private Integer orderLineNo;

    @Column(name = "BILLED_YN", length = 1)
    private String billedYn;

    @Column(name = "TO_BE_BILLED_YN", length = 1)
    private String toBeBilledYn;

    @Column(name = "BASE_RATE", precision = 22)
    private Integer baseRate;

    @Column(name = "ADDL_BLNG_FACTOR", precision = 22)
    private Integer additionalBillingFactor;

    @Column(name = "DISCOUNT_PERCENT", precision = 22)
    private Integer discountPercent;

    @Column(name = "EFFECTIVE_CHARGE", precision = 22)
    private Integer effectiveCharge;

    @Column(name = "GROSS_CHARGE", precision = 22)
    private Integer grossCharge;

    @Column(name = "DISCOUNT_VALUE", precision = 22)
    private Integer discountValue;

    @Column(name = "NET_CHARGE", precision = 22)
    private Integer netCharge;

    @Column(name = "BLNG_SERV_CODE", length = 10)
    private String billingServiceCode;

    @Column(name = "PERF_PHYSICIAN_ID", length = 15)
    private String performingPhysicianId;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "CANCELLED_REASON", length = 60)
    private String cancelledReason;

    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;

    @Column(name = "CANCEL_REMARKS", length = 200)
    private String cancelRemarks;

    @Column(name = "REFLEX_TYPE", length = 2)
    private String reflexType;

    @Column(name = "REFERRED_TEST_YN", length = 1)
    private String referredTestYn;

    @Column(name = "REFERRED_LAB_CODE", length = 4)
    private String referredLabCode;

    @Column(name = "DATE_SENT")
    private LocalDateTime dateSent;

    @Column(name = "DATE_RECD")
    private LocalDateTime dateReceived;

    @Column(name = "RELEASED_BY_ID", length = 30)
    private String releasedById;

    @Column(name = "RELEASED_DATE")
    private LocalDateTime releasedDate;

    @Column(name = "RESULT_PRINTED_DATE")
    private LocalDateTime resultPrintedDate;

    @Column(name = "PROCESS_DATE")
    private LocalDateTime processDate;

    @Column(name = "PROCESSED_YN", length = 1)
    private String processedYn;

    @Column(name = "ORDER_TEST_YN", length = 1)
    private String orderTestYn;

    @Column(name = "INCLUDE_SUSPEND_TEST_YN", length = 1)
    private String includeSuspendTestYn;

    @Column(name = "PARENT_REFLEX_TEST", length = 10)
    private String parentReflexTest;

    @Column(name = "BILL_TEST_YN", length = 1)
    private String billTestYn;

    @Column(name = "REFLEX_NON_PERFM_TEST_YN", length = 1)
    private String reflexNonPerformTestYn;

    @Column(name = "REFLEX_SUSP_TEST_YN", length = 1)
    private String reflexSuspendTestYn;

    @Column(name = "SERV_PANEL_IND", length = 1)
    private String servicePanelIndicator;

    @Column(name = "BILL_REVERSED_FOR_CAN_TEST_YN", length = 1)
    private String billReversedForCancelledTestYn;

    @Column(name = "REASON_CODE", length = 4)
    private String reasonCode;

    @Column(name = "HIDE_TEST_YN", length = 1)
    private String hideTestYn;

    @Column(name = "AVERAGE_TAT", precision = 22)
    private Integer averageTat;

    @Column(name = "REASON_DESC", length = 40)
    private String reasonDescription;

    @Column(name = "REASON_DATE")
    private LocalDateTime reasonDate;

    @Column(name = "AVERAGE_TAT_UNIT", length = 4)
    private String averageTatUnit;

    @Column(name = "CAN_DATE_TIME")
    private LocalDateTime cancellationDateTime;

    @Column(name = "CANCELLED_BY_ID", length = 30)
    private String cancelledById;

    @Column(name = "TEST_ATTRIBUTE_FOR_ORDER", length = 10)
    private String testAttributeForOrder;

    @Column(name = "PROC_CODE_SCHEME", length = 20)
    private String procedureCodeScheme;

    @Column(name = "PROC_CODE_RESULTED", length = 30)
    private String procedureCodeResulted;

    @Column(name = "ALTERED_GROUP_YN", length = 1)
    private String alteredGroupYn;

    @Column(name = "PRELIMINARY_RELEASE_YN", length = 1)
    private String preliminaryReleaseYn;

    @Column(name = "PRELIMINARY_RELEASE_IND", length = 2)
    private String preliminaryReleaseIndicator;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "DONOR_SPECIMEN_YN", length = 1)
    private String donorSpecimenYn;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
