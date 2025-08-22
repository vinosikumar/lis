package com.registration.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "OR_ORDER")
public class OrOrder {

    @Id
    @Column(name = "ORDER_ID", nullable = false, length = 15)
    private String orderId;

    @Column(name = "ORDER_TYPE_CODE", nullable = false, length = 4)
    private String orderTypeCode;

    @Column(name = "ORDER_CATEGORY", nullable = false, length = 2)
    private String orderCategory;

    @Column(name = "CONTR_SYS_ID", nullable = false, length = 2)
    private String contrSysId;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "PATIENT_CLASS", nullable = false, length = 2)
    private String patientClass;

    @Column(name = "ORDERING_FACILITY_ID", nullable = false, length = 2)
    private String orderingFacilityId;

    @Column(name = "ENCOUNTER_ID", nullable = true)
    private Long encounterId;

    @Column(name = "EPISODE_ID", nullable = true)
    private Long episodeId;

    @Column(name = "EPISODE_VISIT_NUM", nullable = true)
    private Long episodeVisitNum;

    @Column(name = "SOURCE_TYPE", nullable = true, length = 1)
    private String sourceType;

    @Column(name = "SOURCE_CODE", nullable = true, length = 6)
    private String sourceCode;

    @Column(name = "DISCHARGE_IND", nullable = true, length = 1)
    private String dischargeInd;

    @Column(name = "ORD_DATE_TIME", nullable = true)
    private Date ordDateTime;

    @Column(name = "ORD_PRACT_ID", nullable = true, length = 15)
    private String ordPractId;

    @Column(name = "PRIORITY", nullable = true, length = 1)
    private String priority;

    @Column(name = "ORD_AUTH_REQD_YN", nullable = false, length = 1)
    private String ordAuthReqdYn;

    @Column(name = "ORD_AUTH_LEVEL", nullable = true, length = 1)
    private String ordAuthLevel;

    @Column(name = "ORD_AUTH_BY_PRACT_ID", nullable = true, length = 15)
    private String ordAuthByPractId;

    @Column(name = "ORD_AUTH_DATE_TIME", nullable = true)
    private Date ordAuthDateTime;

    @Column(name = "ORD_APPR_REQD_YN", nullable = false, length = 1)
    private String ordApprReqdYn;

    @Column(name = "ORD_APPR_BY_USER_ID", nullable = true, length = 30)
    private String ordApprByUserId;

    @Column(name = "ORD_APPR_DATE_TIME", nullable = true)
    private Date ordApprDateTime;

    @Column(name = "ORD_COSIGN_REQD_YN", nullable = false, length = 1)
    private String ordCosignReqdYn;

    @Column(name = "ORD_COSIGN_LEVEL", nullable = true, length = 1)
    private String ordCosignLevel;

    @Column(name = "ORD_COSIGN_BY_PRACT_ID", nullable = true, length = 15)
    private String ordCosignByPractId;

    @Column(name = "ORD_COSIGN_DATE_TIME", nullable = true)
    private Date ordCosignDateTime;

    @Column(name = "ORD_CONSENT_REQD_YN", nullable = false, length = 1)
    private String ordConsentReqdYn;

    @Column(name = "ORD_CONSENT_BY_ID", nullable = true, length = 30)
    private String ordConsentById;

    @Column(name = "ORD_CONSENT_BY_DATE_TIME", nullable = true)
    private Date ordConsentByDateTime;

    @Column(name = "ORD_PRINT_DATE_TIME", nullable = true)
    private Date ordPrintDateTime;

    @Column(name = "BILL_YN", nullable = false, length = 1)
    private String billYn;

    @Column(name = "CAN_REASON", nullable = true, length = 255)
    private String canReason;

    @Column(name = "CONT_ORDER_IND", nullable = true, length = 2)
    private String contOrderInd;

    @Column(name = "PERFORMING_FACILITY_ID", nullable = true, length = 2)
    private String performingFacilityId;

    @Column(name = "PERFORMING_SYS_ID", nullable = true, length = 2)
    private String performingSysId;

    @Column(name = "PERFORMING_DEPTLOC_TYPE", nullable = true, length = 1)
    private String performingDeptLocType;

    @Column(name = "PERFORMING_DEPTLOC_CODE", nullable = true, length = 6)
    private String performingDeptLocCode;

    @Column(name = "PERFORMING_PRACT_ID", nullable = true, length = 15)
    private String performingPractId;

    @Column(name = "PERFORMING_MED_ID", nullable = true, length = 10)
    private String performingMedId;

    @Column(name = "RESULT_AUTH_REQD_YN", nullable = false, length = 1)
    private String resultAuthReqdYn;

    @Column(name = "CHILD_ORDER_YN", nullable = false, length = 1)
    private String childOrderYn;

    @Column(name = "PARENT_ORDER_ID", nullable = true, length = 15)
    private String parentOrderId;

    @Column(name = "ORDER_SET_YN", nullable = false, length = 1)
    private String orderSetYn;

    @Column(name = "ORDER_SET_ID", nullable = true, length = 15)
    private String orderSetId;

    @Column(name = "IV_PREP_YN", nullable = true, length = 1)
    private String ivPrepYn;

    @Column(name = "ORDER_FIELDS_DISPLAY_TEXT", nullable = true, length = 500)
    private String orderFieldsDisplayText;

    @Column(name = "ORDER_STATUS", nullable = true, length = 2)
    private String orderStatus;

    @Column(name = "RESULT_STATUS", nullable = true, length = 2)
    private String resultStatus;

    @Column(name = "ORDER_MODE", nullable = true, length = 4)
    private String orderMode;

    @Column(name = "ORDER_SET_CODE", nullable = true, length = 20)
    private String orderSetCode;

    @Column(name = "REGN_DATE_TIME", nullable = true)
    private Date regnDateTime;

    @Column(name = "REGN_PRACT_ID", nullable = true, length = 30)
    private String regnPractId;

    @Column(name = "RESUME_ORDER_ON_GEN", nullable = true, length = 1)
    private String resumeOrderOnGen;

    @Column(name = "REF_FACILITY_ID", nullable = true, length = 10)
    private String refFacilityId;

    @Column(name = "REF_DATE_TIME", nullable = true)
    private Date refDateTime;

    @Column(name = "REF_SENT_PRACT_ID", nullable = true, length = 30)
    private String refSentPractId;

    @Column(name = "REF_SENT_REMARKS", nullable = true, length = 500)
    private String refSentRemarks;

    @Column(name = "REF_REPORT_PRACT_ID", nullable = true, length = 30)
    private String refReportPractId;

    @Column(name = "REF_REPORT_DATE_TIME", nullable = true)
    private Date refReportDateTime;

    @Column(name = "REF_RECIEVED_DATE_TIME", nullable = true)
    private Date refRecievedDateTime;

    @Column(name = "REF_RECIEVED_PRACT_ID", nullable = true, length = 30)
    private String refRecievedPractId;

    @Column(name = "REF_RECIEVED_REMARKS", nullable = true, length = 500)
    private String refRecievedRemarks;

    @Column(name = "SEC_ORDER_YN", nullable = true, length = 1)
    private String secOrderYn;

    @Column(name = "SEC_ORDER_STAGE", nullable = true, length = 1)
    private String secOrderStage;

    @Column(name = "PRI_ORDER_ID", nullable = true, length = 15)
    private String priOrderId;

    @Column(name = "OLD_ENCOUNTER_ID", nullable = true)
    private Long oldEncounterId;

    @Column(name = "OLD_EPISODE_ID", nullable = true)
    private Long oldEpisodeId;

    @Column(name = "OLD_VISIT_NUM", nullable = true)
    private Long oldVisitNum;

    @Column(name = "OLD_SOURCE_TYPE", nullable = true, length = 1)
    private String oldSourceType;

    @Column(name = "OLD_SOURCE_CODE", nullable = true, length = 6)
    private String oldSourceCode;

    @Column(name = "SOURCE_ACCESSION_TYPE", nullable = true, length = 2)
    private String sourceAccessionType;

    @Column(name = "SOURCE_ACCESSION_NUM", nullable = true, length = 16)
    private String sourceAccessionNum;

    @Column(name = "TRN_GROUP_REF", nullable = true, length = 20)
    private String trnGroupRef;

    @Column(name = "ORIG_PERFORMING_FACILITY_ID", nullable = true, length = 2)
    private String origPerformingFacilityId;

    @Column(name = "ORIG_PERFORMING_DEPTLOC_TYPE", nullable = true, length = 1)
    private String origPerformingDeptLocType;

    @Column(name = "ORIG_PERFORMING_DEPTLOC_CODE", nullable = true, length = 6)
    private String origPerformingDeptLocCode;

    @Column(name = "ORIG_SOURCE_TYPE", nullable = true, length = 1)
    private String origSourceType;

    @Column(name = "ORIG_SOURCE_CODE", nullable = true, length = 6)
    private String origSourceCode;

    @Column(name = "PERFORMING_APPL_ID", nullable = true, length = 5)
    private String performingApplId;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "CATALOG_SPLTY_CODE", nullable = true, length = 4)
    private String catalogSpltyCode;

    @Column(name = "HAS_SEC_ORDER_YN", nullable = false, length = 1)
    private String hasSecOrderYn;

    @Column(name = "REP_GROUP_REF", nullable = true, length = 30)
    private String repGroupRef;

    @Column(name = "CUST_REPORT_ID", nullable = true, length = 30)
    private String custReportId;

    @Column(name = "PREV_ORDER_STATUS", nullable = true, length = 2)
    private String prevOrderStatus;

    @Column(name = "REROUTE_REASON", nullable = true, length = 2000)
    private String rerouteReason;

    @Column(name = "REROUTE_DONE_BY", nullable = true, length = 30)
    private String rerouteDoneBy;

    @Column(name = "REROUTE_DATE_TIME", nullable = true)
    private Date rerouteDateTime;

    @Column(name = "HOME_LEAVE_MEDN_YN", nullable = true, length = 1)
    private String homeLeaveMednYn;

    @Column(name = "CATEGORY_NUMBER", nullable = true, length = 30)
    private String categoryNumber;

    @Column(name = "ORDER_MSG_FLAG", nullable = true, length = 1)
    private String orderMsgFlag;

    @Column(name = "OP_DISCH_IND", nullable = true, length = 1)
    private String opDischInd;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", nullable = true, length = 1)
    private String dataLifeCycleFlag;

    // Getters and Setters for each field
}
