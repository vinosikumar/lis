package com.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

import com.order.composite.RlRequestDetailsId;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_REQUEST_DETAIL")
public class RlRequestDetails {

  @EmbeddedId
  private RlRequestDetailsId id;

  @Column(name = "GROUP_TEST_YN")
  private String groupTestYn;

  @Column(name = "NUM_TESTS")
  private Integer numTests;

  @Column(name = "NUM_ESSENTIAL")
  private Integer numEssential;

  @Column(name = "RESULT_STATUS")
  private String resultStatus;

  @Column(name = "PRINT_YN")
  private String printYn;

  @Column(name = "NUMERIC_RESULT")
  private String numericResult;

  @Column(name = "NUMERIC_PREFIX")
  private String numericPrefix;

  @Column(name = "LINE_NO")
  private Integer lineNo;

  @Column(name = "ORDER_LINE_NO")
  private Integer orderLineNo;

  @Column(name = "BILLED_YN")
  private String billedYn;

  @Column(name = "TO_BE_BILLED_YN")
  private String toBeBilledYn;

  @Column(name = "BASE_RATE")
  private Double baseRate;

  @Column(name = "ADDL_BLNG_FACTOR")
  private Double additionalBillingFactor;

  @Column(name = "DISCOUNT_PERCENT")
  private Double discountPercent;

  @Column(name = "EFFECTIVE_CHARGE")
  private Double effectiveCharge;

  @Column(name = "GROSS_CHARGE")
  private Double grossCharge;

  @Column(name = "DISCOUNT_VALUE")
  private Double discountValue;

  @Column(name = "NET_CHARGE")
  private Double netCharge;

  @Column(name = "BLNG_SERV_CODE")
  private String billingServiceCode;

  @Column(name = "PERF_PHYSICIAN_ID")
  private String performingPhysicianId;

  @Column(name = "SECTION_CODE")
  private String sectionCode;

  @Column(name = "CANCELLED_YN")
  private String cancelledYn;

  @Column(name = "CANCELLED_REASON")
  private String cancelledReason;

  @Column(name = "CANCEL_CODE")
  private String cancelCode;

  @Column(name = "CANCEL_REMARKS")
  private String cancelRemarks;

  @Column(name = "REFLEX_TYPE")
  private String reflexType;

  @Column(name = "REFERRED_TEST_YN")
  private String referredTestYn;

  @Column(name = "REFERRED_LAB_CODE")
  private String referredLabCode;

  @Column(name = "DATE_SENT")
  private Date dateSent;

  @Column(name = "DATE_RECD")
  private Date dateReceived;

  @Column(name = "RELEASED_BY_ID")
  private String releasedById;

  @Column(name = "RELEASED_DATE")
  private Date releasedDate;

  @Column(name = "RESULT_PRINTED_DATE")
  private Date resultPrintedDate;

  @Column(name = "PROCESS_DATE")
  private Date processDate;

  @Column(name = "PROCESSED_YN")
  private String processedYn;

  @Column(name = "ORDER_TEST_YN")
  private String orderTestYn;

  @Column(name = "INCLUDE_SUSPEND_TEST_YN")
  private String includeSuspendTestYn;

  @Column(name = "PARENT_REFLEX_TEST")
  private String parentReflexTest;

  @Column(name = "BILL_TEST_YN")
  private String billTestYn;

  @Column(name = "REFLEX_NON_PERFM_TEST_YN")
  private String reflexNonPerformedTestYn;

  @Column(name = "REFLEX_SUSP_TEST_YN")
  private String reflexSuspendTestYn;

  @Column(name = "SERV_PANEL_IND")
  private String servicePanelIndicator;

  @Column(name = "BILL_REVERSED_FOR_CAN_TEST_YN")
  private String billReversedForCancelledTestYn;

  @Column(name = "REASON_CODE")
  private String reasonCode;

  @Column(name = "HIDE_TEST_YN")
  private String hideTestYn;

  @Column(name = "AVERAGE_TAT")
  private Double averageTat;

  @Column(name = "REASON_DESC")
  private String reasonDescription;

  @Column(name = "REASON_DATE")
  private Date reasonDate;

  @Column(name = "AVERAGE_TAT_UNIT")
  private String averageTatUnit;

  @Column(name = "CAN_DATE_TIME")
  private Date cancellationDateTime;

  @Column(name = "CANCELLED_BY_ID")
  private String cancelledById;

  @Column(name = "TEST_ATTRIBUTE_FOR_ORDER")
  private String testAttributeForOrder;

  @Column(name = "PROC_CODE_SCHEME")
  private String procedureCodeScheme;

  @Column(name = "PROC_CODE_RESULTED")
  private String procedureCodeResulted;

  @Column(name = "ALTERED_GROUP_YN")
  private String alteredGroupYn;

  @Column(name = "PRELIMINARY_RELEASE_YN")
  private String preliminaryReleaseYn;

  @Column(name = "PRELIMINARY_RELEASE_IND")
  private String preliminaryReleaseIndicator;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "DONOR_SPECIMEN_YN")
  private String donorSpecimenYn;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Column(name = "MODIFIED_DATE")
  private Date modifiedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWorkstationNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWorkstationNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

  @Column(name = "DATA_LIFE_CYCLE_FLAG")
  private String dataLifeCycleFlag;

}
