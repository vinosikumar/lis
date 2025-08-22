package com.registration.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_LINE")
public class OrOrderLine {

  @Id
  @Column(name = "ORDER_ID")
  private String orderId;

  @Column(name = "ORDER_LINE_NUM")
  private Integer orderLineNum;

  @Column(name = "ORDER_CATALOG_CODE")
  private String orderCatalogCode;

  @Column(name = "CATALOG_DESC")
  private String catalogDesc;

  @Column(name = "CATALOG_SYNONYM_DC")
  private String catalogSynonymDc;

  @Column(name = "CATALOG_SYNONYM_AD")
  private String catalogSynonymAd;

  @Column(name = "CATALOG_SYNONYM")
  private String catalogSynonym;

  @Column(name = "ORDER_CATALOG_NATURE")
  private String orderCatalogNature;

  @Column(name = "ORDER_TYPE_CODE")
  private String orderTypeCode;

  @Column(name = "ORDER_CATEGORY")
  private String orderCategory;

  @Column(name = "ORD_DATE_TIME")
  private LocalDateTime ordDateTime;

  @Column(name = "PRIORITY")
  private String priority;

  @Column(name = "ORD_AUTH_REQD_YN")
  private String ordAuthReqdYn;

  @Column(name = "ORD_AUTH_REASON")
  private String ordAuthReason;

  @Column(name = "ORD_APPR_REQD_YN")
  private String ordApprReqdYn;

  @Column(name = "ORD_COSIGN_REQD_YN")
  private String ordCosignReqdYn;

  @Column(name = "ORD_CONSENT_REQD_YN")
  private String ordConsentReqdYn;

  @Column(name = "START_DATE_TIME")
  private LocalDateTime startDateTime;

  @Column(name = "FORM_CODE")
  private String formCode;

  @Column(name = "ROUTE_CODE")
  private String routeCode;

  @Column(name = "QTY_VALUE")
  private BigDecimal qtyValue;

  @Column(name = "QTY_UNIT")
  private String qtyUnit;

  @Column(name = "FREQ_CODE")
  private String freqCode;

  @Column(name = "DURN_VALUE")
  private Integer durnValue;

  @Column(name = "DURN_TYPE")
  private String durnType;

  @Column(name = "LINE_FIELDS_DISPLAY_TEXT")
  private String lineFieldsDisplayText;

  @Column(name = "ITEM_NARRATION")
  private String itemNarration;

  @Column(name = "NEXT_SCHED_DATE")
  private LocalDateTime nextSchedDate;

  @Column(name = "END_DATE_TIME")
  private LocalDateTime endDateTime;

  @Column(name = "AUTO_STOP_DATE_TIME")
  private LocalDateTime autoStopDateTime;

  @Column(name = "ORDER_QTY")
  private BigDecimal orderQty;

  @Column(name = "ORDER_UOM")
  private String orderUom;

  @Column(name = "APPT_REQD_YN")
  private String apptReqdYn;

  @Column(name = "APPT_DATE_TIME")
  private LocalDateTime apptDateTime;

  @Column(name = "APPT_REF_NUM")
  private String apptRefNum;

  @Column(name = "RESULT_APPLICABLE_YN")
  private String resultApplicableYn;

  @Column(name = "RESULT_AUTH_REQD_YN")
  private String resultAuthReqdYn;

  @Column(name = "BILL_YN")
  private String billYn;

  @Column(name = "BILLED_YN")
  private String billedYn;

  @Column(name = "CONT_ORDER_IND")
  private String contOrderInd;

  @Column(name = "REFILL_SINGLE_CONT_ORDER_YN")
  private String refillSingleContOrderYn;

  @Column(name = "NUM_OF_REFILLS")
  private Integer numOfRefills;

  @Column(name = "CHILD_ORDER_YN")
  private String childOrderYn;

  @Column(name = "PARENT_ORDER_ID")
  private String parentOrderId;

  @Column(name = "PARENT_ORDER_LINE_NUM")
  private Integer parentOrderLineNum;

  @Column(name = "ORDER_SET_ID")
  private String orderSetId;

  @Column(name = "ORDER_SET_LINE_NUM")
  private Integer orderSetLineNum;

  @Column(name = "ORD_PRACT_ID")
  private String ordPractId;

  @Column(name = "ORD_SET_DATE_TIME")
  private LocalDateTime ordSetDateTime;

  @Column(name = "AMD_PRACT_ID")
  private String amdPractId;

  @Column(name = "AMD_DATE_TIME")
  private LocalDateTime amdDateTime;
  @Column(name = "HOLD_PRACT_ID")
  private String holdPractId;

  @Column(name = "HOLD_DATE_TIME")
  private LocalDateTime holdDateTime;

  @Column(name = "RESUME_PRACT_ID")
  private String resumePractId;

  @Column(name = "RESUME_DATE_TIME")
  private LocalDateTime resumeDateTime;

  @Column(name = "DISC_PRACT_ID")
  private String discPractId;

  @Column(name = "DISC_DATE_TIME")
  private LocalDateTime discDateTime;

  @Column(name = "CAN_PRACT_ID")
  private String canPractId;

  @Column(name = "CAN_DATE_TIME")
  private LocalDateTime canDateTime;

  @Column(name = "CAN_LINE_REASON")
  private String canLineReason;

  @Column(name = "LAST_ACTION_TYPE")
  private String lastActionType;

  @Column(name = "LAST_ACTION_REASON_DESC")
  private String lastActionReasonDesc;

  @Column(name = "ACCESSION_NUM")
  private String accessionNum;

  @Column(name = "ACCESSION_LINE_NUM")
  private Integer accessionLineNum;

  @Column(name = "ORDER_LINE_STATUS")
  private String orderLineStatus;

  @Column(name = "RESULT_LINE_STATUS")
  private String resultLineStatus;

  @Column(name = "SEC_ORDER_YN")
  private String secOrderYn;

  @Column(name = "SEC_ORDER_STAGE")
  private String secOrderStage;

  @Column(name = "PRI_ORDER_ID")
  private String priOrderId;

  @Column(name = "PRI_ORDER_LINE_NUM")
  private Integer priOrderLineNum;

  @Column(name = "COMPLETE_REMARKS")
  private String completeRemarks;

  @Column(name = "COMPLETE_DATE_TIME")
  private LocalDateTime completeDateTime;

  @Column(name = "ACTIVITY_TYPE")
  private String activityType;

  @Column(name = "REFERRAL_YN")
  private String referralYn;

  @Column(name = "APPT_LOCN")
  private String apptLocn;

  @Column(name = "APPT_RESCHED_YN")
  private String apptReschedYn;

  @Column(name = "APPT_RESCHED_REASON")
  private String apptReschedReason;

  @Column(name = "NO_OF_RESCHEDULES")
  private Integer noOfReschedules;

  @Column(name = "CHARGE_TYPE_CODE")
  private String chargeTypeCode;

  @Column(name = "ORD_CONSENT_STAGE")
  private String ordConsentStage;

  @Column(name = "ORD_CONSENT_STATUS")
  private String ordConsentStatus;

  @Column(name = "IMAGE_REF_YN")
  private String imageRefYn;

  @Column(name = "NOTIFY_YN")
  private String notifyYn;

  @Column(name = "EXT_APPL_ACCESSION_NUM")
  private Integer extApplAccessionNum;

  @Column(name = "NUM_OF_CONSENT_REQ_BO")
  private Integer numOfConsentReqBo;

  @Column(name = "NUM_OF_CONSENT_REQ_BR")
  private Integer numOfConsentReqBr;

  @Column(name = "FUTURE_ORDER_CHARGE_LATER_YN")
  private String futureOrderChargeLaterYn;

  @Column(name = "REJECTED_MNEMONIC_EXIST_YN")
  private String rejectedMnemonicExistYn;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  private LocalDateTime addedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
  private LocalDateTime modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

  @Column(name = "OCURRANCE_NUM")
  private Integer occuranceNum;

  @Column(name = "CATALOG_SPLTY_CODE")
  private String catalogSpltyCode;

  @Column(name = "HAS_SEC_ORDER_YN")
  private String hasSecOrderYn;

  @Column(name = "FUTURE_ORDER_YN")
  private String futureOrderYn;

  @Column(name = "ADDED_MODULE_ID")
  private String addedModuleId;

  @Column(name = "REASON_FOR_ADDITION")
  private String reasonForAddition;

  @Column(name = "FORCE_COSIGN_YN")
  private String forceCosignYn;

  @Column(name = "ORG_ORDER_ID")
  private String orgOrderId;

  @Column(name = "CANCELLED_BY_SYS_YN")
  private String cancelledBySysYn;

  @Column(name = "BILLING_PACKAGE_REF")
  private BigDecimal billingPackageRef;

  @Column(name = "LAST_MODIFIED_DATE")
  private LocalDateTime lastModifiedDate;

  @Column(name = "LAST_MODIFIED_BY_ID")
  private String lastModifiedById;

  @Column(name = "LAST_MODIFIED_REASON")
  private String lastModifiedReason;

  @Column(name = "TRN_GROUP_REF")
  private String trnGroupRef;

  @Column(name = "REP_GROUP_REF")
  private String repGroupRef;

  @Column(name = "REF_DATE_TIME")
  private LocalDateTime refDateTime;

  @Column(name = "REF_FACILITY_ID")
  private String refFacilityId;

  @Column(name = "REF_RECIEVED_DATE_TIME")
  private LocalDateTime refReceivedDateTime;

  @Column(name = "REF_RECIEVED_PRACT_ID")
  private String refReceivedPractId;

  @Column(name = "REF_RECIEVED_REMARKS")
  private String refReceivedRemarks;

  @Column(name = "REF_REPORT_DATE_TIME")
  private LocalDateTime refReportDateTime;

  @Column(name = "REF_REPORT_PRACT_ID")
  private String refReportPractId;

  @Column(name = "REF_SENT_PRACT_ID")
  private String refSentPractId;

  @Column(name = "REF_SENT_REMARKS")
  private String refSentRemarks;

  @Column(name = "DISCONTINUE_REFUND_YN")
  private String discontinueRefundYn;

  @Column(name = "DICONTINUE_REFUND_DATE")
  private LocalDateTime discontinueRefundDate;

  @Column(name = "PREV_ORDER_LINE_STATUS")
  private String prevOrderLineStatus;

  @Column(name = "VERBAL_ORDER_WITNESS_BY_ID")
  private String verbalOrderWitnessById;

  @Column(name = "DUP_OVERRIDE_REASON")
  private String dupOverrideReason;

  @Column(name = "BATCH_DTL_STR")
  private String batchDtlStr;

  @Column(name = "NO_OF_RESULT_VIEWERS")
  private Integer noOfResultViewers;

  @Column(name = "BARCODE_APPL")
  private String barcodeAppl;

  @Column(name = "ITEM_NARRATION_FREE_FMT", columnDefinition = "CLOB")
  private String itemNarrationFreeFmt;

  @Column(name = "INSTRUCTION_TYPE")
  private String instructionType;

  @Column(name = "STATUS_HIPERLINK_YN")
  private String statusHiperlinkYn;

  @Column(name = "FPP_YN")
  private String fppYn;

  @Column(name = "FPP_CATEGORY")
  private String fppCategory;

  @Column(name = "ORDER_MSG_FLAG")
  private String orderMsgFlag;

  @Column(name = "FREQ_ORDER_SPLIT_INDVI_YN")
  private String freqOrderSplitIndviYn;

  @Column(name = "STUDY_ID")
  private String studyId;

  @Column(name = "BILLING_STATUS")
  private String billingStatus;

  @Column(name = "DATA_LIFE_CYCLE_FLAG")
  private String dataLifeCycleFlag;
}
