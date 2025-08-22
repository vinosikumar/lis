package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_PARAM_FOR_FACILITY")
public class RlParamForFacility {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "BL_INTERFACE_YN")
    private String blInterfaceYn;

    @Column(name = "BL_SAMPLE_TASK_YN")
    private String blSampleTaskYn;

    @Column(name = "BT_INTERFACE_YN")
    private String btInterfaceYn;

    @Column(name = "BD_INTERFACE_YN")
    private String bdInterfaceYn;

    @Column(name = "DOC_TYPE_CODE")
    private String docTypeCode;

    @Column(name = "SHIFT_1_START_TIME")
    private Date shift1StartTime;

    @Column(name = "SHIFT_2_START_TIME")
    private Date shift2StartTime;

    @Column(name = "SHIFT_3_START_TIME")
    private Date shift3StartTime;

    @Column(name = "RESULT_FILE_HOME_DIR")
    private String resultFileHomeDir;

    @Column(name = "PRINT_DISCH_PAT_RESULT_YN")
    private String printDischPatResultYn;

    @Column(name = "PRINT_INPATIENT_YN")
    private String printInpatientYn;

    @Column(name = "PRINT_OUTPATIENT_YN")
    private String printOutpatientYn;

    @Column(name = "PRINT_REFERRAL_YN")
    private String printReferralYn;

    @Column(name = "PRINT_EXTERNAL_YN")
    private String printExternalYn;

    @Column(name = "PRINT_EMERGENCY_YN")
    private String printEmergencyYn;

    @Column(name = "LAB_TITLE")
    private String labTitle;

    @Column(name = "LAB_TITLE_2")
    private String labTitle2;

    @Column(name = "LAB_TITLE_3")
    private String labTitle3;

    @Column(name = "LAB_TITLE_4")
    private String labTitle4;

    @Column(name = "LAB_TITLE_5")
    private String labTitle5;

    @Column(name = "RESULT_REP_PG_LEN")
    private Integer resultRepPgLen;

    @Column(name = "REFLEX_SUSP_TEST_YN")
    private String reflexSuspTestYn;

    @Column(name = "REFLEX_NON_PERFM_TEST_YN")
    private String reflexNonPerfmTestYn;

    @Column(name = "REG_POSSIBLE_BEFORE_COLL_YN")
    private String regPossibleBeforeCollYn;

    @Column(name = "MAX_PERIOD_AHEAD_REGN_OP")
    private Integer maxPeriodAheadRegnOp;

    @Column(name = "MAX_PERIOD_AHEAD_REGN_AE")
    private Integer maxPeriodAheadRegnAe;

    @Column(name = "PREV_IP_ENCOUNTER_ALLOWED")
    private Integer prevIpEncounterAllowed;

    @Column(name = "PERF_PHYS_IN_FOLIO_YN")
    private String perfPhysInFolioYn;

    @Column(name = "SUSCEPTIBILITY_VALID_IND")
    private String susceptibilityValidInd;

    @Column(name = "LABEL_PRINT_FOREGND_YN")
    private String labelPrintForegndYn;

    @Column(name = "DIRECT_REGISTRATION_YN")
    private String directRegistrationYn;

    @Column(name = "REP_PRINT_FOR_DISCH_YN")
    private String repPrintForDischYn;

    @Column(name = "REP_INPATIENT_YN")
    private String repInpatientYn;

    @Column(name = "REP_OUTPATIENT_YN")
    private String repOutpatientYn;

    @Column(name = "REP_REFERRAL_YN")
    private String repReferralYn;

    @Column(name = "REP_EXTERNAL_YN")
    private String repExternalYn;

    @Column(name = "REP_EMERGENCY_YN")
    private String repEmergencyYn;

    @Column(name = "FAX_FOR_DISCH_YN")
    private String faxForDischYn;

    @Column(name = "FAX_INPATIENT_YN")
    private String faxInpatientYn;

    @Column(name = "FAX_OUTPATIENT_YN")
    private String faxOutpatientYn;

    @Column(name = "FAX_REFERRAL_YN")
    private String faxReferralYn;

    @Column(name = "FAX_EXTERNAL_YN")
    private String faxExternalYn;

    @Column(name = "FAX_EMERGENCY_YN")
    private String faxEmergencyYn;

    @Column(name = "EMAIL_FOR_DISCH_YN")
    private String emailForDischYn;

    @Column(name = "EMAIL_INPATIENT_YN")
    private String emailInpatientYn;

    @Column(name = "EMAIL_OUTPATIENT_YN")
    private String emailOutpatientYn;

    @Column(name = "EMAIL_REFERRAL_YN")
    private String emailReferralYn;

    @Column(name = "EMAIL_EXTERNAL_YN")
    private String emailExternalYn;

    @Column(name = "EMAIL_EMERGENCY_YN")
    private String emailEmergencyYn;

    @Column(name = "REQUEST_NUM_PREFIX")
    private String requestNumPrefix;

    @Column(name = "LAST_REQ_NUM_DATETIME")
    private Date lastReqNumDatetime;

    @Column(name = "NEXT_REQUEST_NUM")
    private Integer nextRequestNum;

    @Column(name = "NEXT_INF_SERIAL")
    private Integer nextInfSerial;

    @Column(name = "ALLOWED_TIME_TO_MODIFY")
    private Integer allowedTimeToModify;

    @Column(name = "PRINT_TEST_NAME_IN_CONTD_PAGE")
    private String printTestNameInContdPage;

    @Column(name = "PORTAL_ORDER_INTERFACE_YN")
    private String portalOrderInterfaceYn;

    @Column(name = "REG_POSSIBLE_BEFORE_DISP_YN")
    private String regPossibleBeforeDispYn;

    @Column(name = "BILL_NN_TEST_YN")
    private String billNnTestYn;

    @Column(name = "FACILITY_SHORT_NAME")
    private String facilityShortName;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "REP_MIC_YN")
    private String repMicYn;

    @Column(name = "DASHBOARD_IND")
    private String dashboardInd;

    @Column(name = "FACILITY_SHORT_NAME_LOC")
    private String facilityShortNameLoc;

    @Column(name = "DFLT_IN_COPY_TO_YN")
    private String dfltInCopyToYn;

    @Column(name = "DFLT_OP_COPY_TO_YN")
    private String dfltOpCopyToYn;

    @Column(name = "DFLT_RF_COPY_TO_YN")
    private String dfltRfCopyToYn;

    @Column(name = "DFLT_EX_COPY_TO_YN")
    private String dfltExCopyToYn;

    @Column(name = "DFLT_EM_COPY_TO_YN")
    private String dfltEmCopyToYn;

    @Column(name = "DFLT_DS_COPY_TO_YN")
    private String dfltDsCopyToYn;

    @Column(name = "DFLT_COPY_TO_LEGEND")
    private String dfltCopyToLegend;

    @Column(name = "PARENT_FACILITY_ID")
    private String parentFacilityId;

    @Column(name = "ALLOW_REGN_IF_DISCH_BILL_GENTD")
    private String allowRegnIfDischBillGentd;

    @Column(name = "PRINT_TEST_METHOD_CODE_YN")
    private String printTestMethodCodeYn;

    @Column(name = "HISTO_CASSETTE_LABEL_INST_CODE")
    private String histoCassetteLabelInstCode;

    @Column(name = "MIC_VALUE_UOM")
    private String micValueUom;

    @Column(name = "HEADER_LOGO_1")
    private String headerLogo1;

    @Column(name = "HEADER_LOGO_2")
    private String headerLogo2;

    @Column(name = "FOOTER_LOGO_1")
    private String footerLogo1;

    @Column(name = "FOOTER_LOGO_2")
    private String footerLogo2;

    @Column(name = "FOOTER_LOGO_3")
    private String footerLogo3;

    @Column(name = "FOOTER_LOGO_4")
    private String footerLogo4;

    @Column(name = "FOOTER_LOGO_5")
    private String footerLogo5;

    @Column(name = "FOOTER_LOGO_6")
    private String footerLogo6;

    @Column(name = "PRINT_MIC_SIGN_YN")
    private String printMicSignYn;

    @Column(name = "REFRESH_MODE")
    private String refreshMode;

    @Column(name = "REFRESH_INTERVAL")
    private Date refreshInterval;

    @Column(name = "VIEW_MIG_PAT_HIST")
    private String viewMigPatHist;

    @Column(name = "SEN_DECI_PLACE")
    private String senDeciPlace;

    @Column(name = "DEPT_RESTR_QURE")
    private String deptRestrQure;
}