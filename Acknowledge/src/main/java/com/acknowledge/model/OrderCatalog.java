package com.acknowledge.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the OR_ORDER_CATALOG table.
 */
@Data
@Entity
@Table(name = "OR_ORDER_CATALOG")
public class OrderCatalog {

    @Column(name = "BILL_BACK_DATE_LIM")
    private Number billBackDateLim;

    @Column(name = "BILL_BACK_DATE_YN")
    private String billBackDateYn;

    @Column(name = "BILL_BACK_PERIOD")
    private Number billBackPeriod;

    @Column(name = "CHARGABLE_TYPE")
    private String chargableType;

    @Column(name = "CPT_CODE")
    private String cptCode;

    @Column(name = "GENERIC_NAME")
    private String genericName;

    @Column(name = "ORG_ITEM_TYPE")
    private String orgItemType;

    @Column(name = "PRI_SPECIALTY")
    private String priSpecialty;

    @Column(name = "PROC_ORD_ITEM_CAT")
    private String procOrdItemCat;

    @Column(name = "DEFAULT_YN")
    private String defaultYn;

    @Column(name = "PROC_CODE")
    private String procCode;

    @Column(name = "PROC_OR_GROUP")
    private String procOrGroup;

    @Column(name = "PROC_CODING_SCHEME")
    private String procCodingScheme;

    @Column(name = "CONSENT_FORM_LIST")
    private String consentFormList;

    @Column(name = "NUM_OF_CONSENT_REQ_BO")
    private Number numOfConsentReqBo;

    @Column(name = "NUM_OF_CONSENT_REQ_BR")
    private Number numOfConsentReqBr;

    @Column(name = "EFF_STATUS")
    private String effStatus;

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

    @Column(name = "CLIN_CMTS_REQD_YN")
    private String clinCmtsReqdYn;

    @Column(name = "SPLTY_SPECI_REQD_YN")
    private String spltySpeciReqdYn;

    @Column(name = "PRI_SPLTY_CODE")
    private String priSpltyCode;

    @Column(name = "LINKED_VACCINE_ID")
    private String linkedVaccineId;

    @Column(name = "ORD_SET_CHARGE_PAT_YN")
    private String ordSetChargePatYn;

    @Column(name = "FOLLOW_VISIT_TYPE_YN")
    private String followVisitTypeYn;

    @Column(name = "DUP_REASON_REQD_YN")
    private String dupReasonReqdYn;

    @Column(name = "BARCODE_REQD_YN")
    private String barcodeReqdYn;

    @Column(name = "PRN_REGD_ORD")
    private String prnRegdOrd;

    @Column(name = "INVOKE_INSTRN_WINDOW_YN")
    private String invokeInstrnWindowYn;

    @Column(name = "INSTRN_CONTENT_TYPE")
    private String instrnContentType;

    @Column(name = "TPN_ITEM_YN")
    private String tpnItemYn;

    @Column(name = "FPP_YN")
    private String fppYn;

    @Column(name = "FPP_CATEGORY")
    private String fppCategory;

    @Column(name = "FREQ_ORDER_SPLIT_INDVI_YN")
    private String freqOrderSplitIndviYn;

    @Column(name = "STAT_WARN_TURN_AROUND_TIME")
    private Number statWarnTurnAroundTime;

    @Column(name = "STAT_WARN_TURN_AROUND_TYPE")
    private String statWarnTurnAroundType;

    @Column(name = "URGE_WARN_TURN_AROUND_TIME")
    private Number urgeWarnTurnAroundTime;

    @Column(name = "URGE_WARN_TURN_AROUND_TYPE")
    private String urgeWarnTurnAroundType;

    @Column(name = "ROUT_WARN_TURN_AROUND_TIME")
    private Number routWarnTurnAroundTime;

    @Column(name = "ROUT_WARN_TURN_AROUND_TYPE")
    private String routWarnTurnAroundType;

    @Id
    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "ORDER_CATEGORY")
    private String orderCategory;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "SECURITY_LEVEL")
    private String securityLevel;

    @Column(name = "ORDER_CATALOG_NATURE")
    private String orderCatalogNature;

    @Column(name = "CONSENT_REQD_YN")
    private String consentReqdYn;

    @Column(name = "CONSENT_FORM_ID")
    private String consentFormId;

    @Column(name = "PROMPT_ALERT_YN")
    private String promptAlertYn;

    @Column(name = "PROMPT_ALERT_MSG")
    private String promptAlertMsg;

    @Column(name = "QTY_REQD_YN")
    private String qtyReqdYn;

    @Column(name = "QTY_UOM")
    private String qtyUom;

    @Column(name = "SPLIT_DOSE_YN")
    private String splitDoseYn;

    @Column(name = "TAPER_DOSE_YN")
    private String taperDoseYn;

    @Column(name = "FREQ_APPLICABLE_YN")
    private String freqApplicableYn;

    @Column(name = "SOFT_STOP_YN")
    private String softStopYn;

    @Column(name = "CONT_ORDER_YN")
    private String contOrderYn;

    @Column(name = "REFILL_CONT_ORDER_YN")
    private String refillContOrderYn;

    @Column(name = "CONTINUOUS_FREQ_ORDER")
    private String continuousFreqOrder;

    @Column(name = "FIELD_FORMAT_ID")
    private String fieldFormatId;

    @Column(name = "COMMENT_FORMAT_ID")
    private String commentFormatId;

    @Column(name = "CHK_FOR_DUPL_YN")
    private String chkForDuplYn;

    @Column(name = "CHK_FOR_DUPL_STATUS")
    private String chkForDuplStatus;

    @Column(name = "CHK_FOR_DUPL_AHEAD_ACTION")
    private String chkForDuplAheadAction;

    @Column(name = "CHK_FOR_DUPL_AHEAD_PERIOD")
    private Number chkForDuplAheadPeriod;

    @Column(name = "CHK_FOR_DUPL_AHEAD_UNIT")
    private String chkForDuplAheadUnit;

    @Column(name = "CHK_FOR_DUPL_BEHIND_ACTION")
    private String chkForDuplBehindAction;

    @Column(name = "CHK_FOR_DUPL_BEHIND_PERIOD")
    private Number chkForDuplBehindPeriod;

    @Column(name = "CHK_FOR_DUPL_BEHIND_UNIT")
    private String chkForDuplBehindUnit;

    @Column(name = "ORD_AUTH_LEVEL")
    private String ordAuthLevel;

    @Column(name = "ORD_COSIGN_LEVEL")
    private String ordCosignLevel;

    @Column(name = "ORD_SPL_APPR_LEVEL")
    private String ordSplApprLevel;

    @Column(name = "APPT_REQD_YN")
    private String apptReqdYn;

    @Column(name = "APPT_TIME")
    private Date apptTime;

    @Column(name = "PAT_INSTRN_AGE_SEX_YN")
    private String patInstrnAgeSexYn;

    @Column(name = "DEPT_ONLY_YN")
    private String deptOnlyYn;

    @Column(name = "COMPLETE_ON_ORDER_YN")
    private String completeOnOrderYn;

    @Column(name = "BILL_YN")
    private String billYn;

    @Column(name = "RESULT_APPLICABLE_YN")
    private String resultApplicableYn;

    @Column(name = "RESULT_AUTH_REQD_YN")
    private String resultAuthReqdYn;

    @Column(name = "CHART_RESULT_TYPE")
    private String chartResultType;

    @Column(name = "DISCR_MSR_PANEL_ID")
    private String discrMsrPanelId;

    @Column(name = "CONTR_MOD_ID")
    private String contrModId;

    @Column(name = "CONTR_MSR_PANEL_ID")
    private String contrMsrPanelId;

    @Column(name = "IMAGE_LINK_ID")
    private String imageLinkId;

    @Column(name = "INDEXED_YN")
    private String indexedYn;

    @Column(name = "PRIORITY_APPL")
    private String priorityAppl;

    @Column(name = "ACTIVITY_TYPE")
    private String activityType;

    @Column(name = "CHECK_FOR_DUPL_LEVEL")
    private String checkForDuplLevel;

    @Column(name = "STAT_TURN_AROUND_TIME")
    private Number statTurnAroundTime;

    @Column(name = "STAT_TURN_AROUND_TYPE")
    private String statTurnAroundType;

    @Column(name = "URGENT_TURN_AROUND_TIME")
    private Number urgentTurnAroundTime;

    @Column(name = "URGENT_TURN_AROUND_TYPE")
    private String urgentTurnAroundType;

    @Column(name = "ROUTINE_TURN_AROUND_TIME")
    private Number routineTurnAroundTime;

    @Column(name = "ROUTINE_TURN_AROUND_TYPE")
    private String routineTurnAroundType;

    @Column(name = "CONFIDENTIAL_YN")
    private String confidentialYn;

    @Column(name = "TAPER_UP")
    private String taperUp;

    @Column(name = "APPL_SLIDING_SCALE_YN")
    private String applSlidingScaleYn;

    @Column(name = "STAT_APPT_REQD_YN")
    private String statApptReqdYn;

    @Column(name = "URGENT_APPT_REQD_YN")
    private String urgentApptReqdYn;

    @Column(name = "ROUTINE_APPT_REQD_YN")
    private String routineApptReqdYn;

    @Column(name = "IV_PREP_YN")
    private String ivPrepYn;

    @Column(name = "DISCHARGE_INDICATOR")
    private String dischargeIndicator;

    @Column(name = "CHARGE_TYPE_APPLICABLE")
    private String chargeTypeApplicable;

    @Column(name = "CONSENT_STAGE")
    private String consentStage;

    @Column(name = "ROUTINE_CHK_FOR_DUPL_YN")
    private String routineChkForDuplYn;

    @Column(name = "URGENT_CHK_FOR_DUPL_YN")
    private String urgentChkForDuplYn;

    @Column(name = "STAT_CHK_FOR_DUPL_YN")
    private String statChkForDuplYn;

    @Column(name = "APPT_PREP_TIME")
    private Number apptPrepTime;

    @Column(name = "APPT_PREP_TIME_TYPE")
    private String apptPrepTimeType;

    @Column(name = "ROUTINE_PROMPT_ALERT_YN")
    private String routinePromptAlertYn;

    @Column(name = "URGENT_PROMPT_ALERT_YN")
    private String urgentPromptAlertYn;

    @Column(name = "STAT_PROMPT_ALERT_YN")
    private String statPromptAlertYn;

    @Column(name = "PROC_LINK_APPLICABLE")
    private String procLinkApplicable;

    @Column(name = "TERM_SET_ID")
    private String termSetId;

    @Column(name = "TERM_SET_CODE")
    private String termSetCode;
}
