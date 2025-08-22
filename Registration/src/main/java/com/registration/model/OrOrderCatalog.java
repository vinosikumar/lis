package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import java.util.Date;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_CATALOG")
public class OrOrderCatalog {

    @Id
    @Column(name = "ORDER_CATALOG_CODE", nullable = false, unique = true)
    private String orderCatalogCode;

    @Column(name = "TERM_SET_ID", length = 20)
    private String termSetId;

    @Column(name = "TERM_CODE", length = 30)
    private String termCode;

    @Column(name = "PROC_LINK_APPLICABLE", length = 1)
    private String procLinkApplicable;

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
    private String consentReqd;

    @Column(name = "CONSENT_FORM_ID")
    private String consentFormId;

    @Column(name = "PROMPT_ALERT_YN")
    private String promptAlert;

    @Column(name = "PROMPT_ALERT_MSG")
    private String promptAlertMsg;

    @Column(name = "QTY_REQD_YN")
    private String qtyReqd;

    @Column(name = "QTY_UOM")
    private String qtyUom;

    @Column(name = "SPLIT_DOSE_YN")
    private String splitDose;

    @Column(name = "TAPER_DOSE_YN")
    private String taperDose;

    @Column(name = "FREQ_APPLICABLE_YN")
    private String freqApplicable;

    @Column(name = "SOFT_STOP_YN")
    private String softStop;

    @Column(name = "CONT_ORDER_YN")
    private String contOrder;

    @Column(name = "REFILL_CONT_ORDER_YN")
    private String refillContOrder;

    @Column(name = "CONTINUOUS_FREQ_ORDER")
    private String continuousFreqOrder;

    @Column(name = "FIELD_FORMAT_ID")
    private String fieldFormatId;

    @Column(name = "COMMENT_FORMAT_ID")
    private String commentFormatId;

    @Column(name = "CHK_FOR_DUPL_YN")
    private String chkForDupl;

    @Column(name = "CHK_FOR_DUPL_STATUS")
    private String chkForDuplStatus;

    @Column(name = "CHK_FOR_DUPL_AHEAD_ACTION")
    private String chkForDuplAheadAction;

    @Column(name = "CHK_FOR_DUPL_AHEAD_PERIOD")
    private Integer chkForDuplAheadPeriod;

    @Column(name = "CHK_FOR_DUPL_AHEAD_UNIT")
    private String chkForDuplAheadUnit;

    @Column(name = "CHK_FOR_DUPL_BEHIND_ACTION")
    private String chkForDuplBehindAction;

    @Column(name = "CHK_FOR_DUPL_BEHIND_PERIOD")
    private Integer chkForDuplBehindPeriod;

    @Column(name = "CHK_FOR_DUPL_BEHIND_UNIT")
    private String chkForDuplBehindUnit;

    @Column(name = "ORD_AUTH_LEVEL")
    private String ordAuthLevel;

    @Column(name = "ORD_COSIGN_LEVEL")
    private String ordCosignLevel;

    @Column(name = "ORD_SPL_APPR_LEVEL")
    private String ordSplApprLevel;

    @Column(name = "APPT_REQD_YN")
    private String apptReqd;

    @Column(name = "APPT_TIME")
    private Date apptTime;

    @Column(name = "PAT_INSTRN_AGE_SEX_YN")
    private String patInstrnAgeSex;

    @Column(name = "DEPT_ONLY_YN")
    private String deptOnly;

    @Column(name = "COMPLETE_ON_ORDER_YN")
    private String completeOnOrder;

    @Column(name = "BILL_YN")
    private String bill;

    @Column(name = "RESULT_APPLICABLE_YN")
    private String resultApplicable;

    @Column(name = "RESULT_AUTH_REQD_YN")
    private String resultAuthReqd;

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
    private String indexed;

    @Column(name = "PRIORITY_APPL")
    private String priorityAppl;

    @Column(name = "ACTIVITY_TYPE")
    private String activityType;

    @Column(name = "CHECK_FOR_DUPL_LEVEL")
    private String checkForDuplLevel;

    @Column(name = "STAT_TURN_AROUND_TIME")
    private Integer statTurnAroundTime;

    @Column(name = "STAT_TURN_AROUND_TYPE")
    private String statTurnAroundType;

    @Column(name = "URGENT_TURN_AROUND_TIME")
    private Integer urgentTurnAroundTime;

    @Column(name = "URGENT_TURN_AROUND_TYPE")
    private String urgentTurnAroundType;

    @Column(name = "ROUTINE_TURN_AROUND_TIME")
    private Integer routineTurnAroundTime;

    @Column(name = "ROUTINE_TURN_AROUND_TYPE")
    private String routineTurnAroundType;

    @Column(name = "CONFIDENTIAL_YN")
    private String confidential;

    @Column(name = "TAPER_UP")
    private String taperUp;

    @Column(name = "APPL_SLIDING_SCALE_YN")
    private String applSlidingScale;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;
}

