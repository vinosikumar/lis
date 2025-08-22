package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "RL_PARAM_FOR_FACILITY")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlParamForFacility {

    @Id
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "BL_INTERFACE_YN", length = 1)
    private String blInterfaceYn;

    @Column(name = "BL_SAMPLE_TASK_YN", length = 1)
    private String blSampleTaskYn;

    @Column(name = "BT_INTERFACE_YN", length = 1)
    private String btInterfaceYn;

    @Column(name = "BD_INTERFACE_YN", length = 1)
    private String bdInterfaceYn;

    @Column(name = "DOC_TYPE_CODE", length = 6)
    private String docTypeCode;

    @Column(name = "SHIFT_1_START_TIME")
    private LocalDateTime shift1StartTime;

    @Column(name = "SHIFT_2_START_TIME")
    private LocalDateTime shift2StartTime;

    @Column(name = "SHIFT_3_START_TIME")
    private LocalDateTime shift3StartTime;

    @Column(name = "RESULT_FILE_HOME_DIR", length = 65)
    private String resultFileHomeDir;

    @Column(name = "PRINT_DISCH_PAT_RESULT_YN", length = 1)
    private String printDischPatResultYn;

    @Column(name = "PRINT_INPATIENT_YN", length = 1)
    private String printInpatientYn;

    @Column(name = "PRINT_OUTPATIENT_YN", length = 1)
    private String printOutpatientYn;

    @Column(name = "PRINT_REFERRAL_YN", length = 1)
    private String printReferralYn;

    @Column(name = "PRINT_EXTERNAL_YN", length = 1)
    private String printExternalYn;

    @Column(name = "PRINT_EMERGENCY_YN", length = 1)
    private String printEmergencyYn;

    @Column(name = "LAB_TITLE", length = 70)
    private String labTitle;

    @Column(name = "LAB_TITLE_2", length = 70)
    private String labTitle2;

    @Column(name = "LAB_TITLE_3", length = 70)
    private String labTitle3;

    @Column(name = "LAB_TITLE_4", length = 70)
    private String labTitle4;

    @Column(name = "LAB_TITLE_5", length = 70)
    private String labTitle5;

    @Column(name = "RESULT_REP_PG_LEN")
    private Integer resultRepPgLen;

    @Column(name = "REFLEX_SUSP_TEST_YN", length = 1)
    private String reflexSuspTestYn;

    @Column(name = "REFLEX_NON_PERFM_TEST_YN", length = 1)
    private String reflexNonPerfmTestYn;

    @Column(name = "REG_POSSIBLE_BEFORE_COLL_YN", length = 1)
    private String regPossibleBeforeCollYn;

    @Column(name = "MAX_PERIOD_AHEAD_REGN_OP")
    private Integer maxPeriodAheadRegnOp;

    @Column(name = "MAX_PERIOD_AHEAD_REGN_AE")
    private Integer maxPeriodAheadRegnAe;

    @Column(name = "PREV_IP_ENCOUNTER_ALLOWED")
    private Integer prevIpEncounterAllowed;

    @Column(name = "PERF_PHYS_IN_FOLIO_YN", length = 1)
    private String perfPhysInFolioYn;

    @Column(name = "SUSCEPTIBILITY_VALID_IND", length = 2)
    private String susceptibilityValidInd;

    @Column(name = "LABEL_PRINT_FOREGND_YN", length = 2)
    private String labelPrintForegndYn;

    @Column(name = "DIRECT_REGISTRATION_YN", length = 1)
    private String directRegistrationYn;

    @Column(name = "REP_PRINT_FOR_DISCH_YN", length = 1)
    private String repPrintForDischYn;

    @Column(name = "REP_INPATIENT_YN", length = 1)
    private String repInpatientYn;

    @Column(name = "REP_OUTPATIENT_YN", length = 1)
    private String repOutpatientYn;

    @Column(name = "REP_REFERRAL_YN", length = 1)
    private String repReferralYn;

    @Column(name = "REP_EXTERNAL_YN", length = 1)
    private String repExternalYn;

    @Column(name = "REP_EMERGENCY_YN", length = 1)
    private String repEmergencyYn;

    @Column(name = "FAX_FOR_DISCH_YN", length = 1)
    private String faxForDischYn;

    @Column(name = "FAX_INPATIENT_YN", length = 1)
    private String faxInpatientYn;

    @Column(name = "FAX_OUTPATIENT_YN", length = 1)
    private String faxOutpatientYn;

    @Column(name = "FAX_REFERRAL_YN", length = 1)
    private String faxReferralYn;

    @Column(name = "FAX_EXTERNAL_YN", length = 1)
    private String faxExternalYn;

    @Column(name = "FAX_EMERGENCY_YN", length = 1)
    private String faxEmergencyYn;

    @Column(name = "EMAIL_FOR_DISCH_YN", length = 1)
    private String emailForDischYn;

    @Column(name = "EMAIL_INPATIENT_YN", length = 1)
    private String emailInpatientYn;

    @Column(name = "EMAIL_OUTPATIENT_YN", length = 1)
    private String emailOutpatientYn;

    @Column(name = "EMAIL_REFERRAL_YN", length = 1)
    private String emailReferralYn;

    @Column(name = "EMAIL_EXTERNAL_YN", length = 1)
    private String emailExternalYn;

    @Column(name = "EMAIL_EMERGENCY_YN", length = 1)
    private String emailEmergencyYn;

    @Column(name = "REQUEST_NUM_PREFIX", length = 2)
    private String requestNumPrefix;

    @Column(name = "LAST_REQ_NUM_DATETIME")
    private LocalDateTime lastReqNumDatetime;

    @Column(name = "NEXT_REQUEST_NUM")
    private Long nextRequestNum;

    @Column(name = "NEXT_INF_SERIAL")
    private Integer nextInfSerial;

    @Column(name = "ALLOWED_TIME_TO_MODIFY")
    private Integer allowedTimeToModify;

    @Column(name = "PRINT_TEST_NAME_IN_CONTD_PAGE", length = 1)
    private String printTestNameInContdPage;

    @Column(name = "PORTAL_ORDER_INTERFACE_YN", length = 1)
    private String portalOrderInterfaceYn;

    @Column(name = "REG_POSSIBLE_BEFORE_DISP_YN", length = 1)
    private String regPossibleBeforeDispYn;

    @Column(name = "BILL_NN_TEST_YN", length = 1)
    private String billNnTestYn;

    @Column(name = "FACILITY_SHORT_NAME", length = 15)
    private String facilityShortName;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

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

    @Column(name = "REP_MIC_YN", length = 1)
    private String repMicYn;

    @Column(name = "DASHBOARD_IND", length = 1)
    private String dashboardInd;

    @Column(name = "FACILITY_SHORT_NAME_LOC", length = 15)
    private String facilityShortNameLoc;

    @Column(name = "DFLT_IN_COPY_TO_YN", length = 1)
    private String dfltInCopyToYn;

    @Column(name = "DFLT_OP_COPY_TO_YN", length = 1)
    private String dfltOpCopyToYn;

    @Column(name = "DFLT_RF_COPY_TO_YN", length = 1)
    private String dfltRfCopyToYn;

    @Column(name = "DFLT_EX_COPY_TO_YN", length = 1)
    private String dfltExCopyToYn;

    @Column(name = "DFLT_EM_COPY_TO_YN", length = 1)
    private String dfltEmCopyToYn;

    @Column(name = "DFLT_DS_COPY_TO_YN", length = 1)
    private String dfltDsCopyToYn;

    @Column(name = "DFLT_COPY_TO_LEGEND", length = 15)
    private String dfltCopyToLegend;

    @Column(name = "PARENT_FACILITY_ID", length = 2)
    private String parentFacilityId;

    @Column(name = "ALLOW_REGN_IF_DISCH_BILL_GENTD", length = 1)
    private String allowRegnIfDischBillGentd;

    @Column(name = "PRINT_TEST_METHOD_CODE_YN", length = 1)
    private String printTestMethodCodeYn;

    @Column(name = "HISTO_CASSETTE_LABEL_INST_CODE", length = 8)
    private String histoCassetteLabelInstCode;

    @Column(name = "MIC_VALUE_UOM", length = 6)
    private String micValueUom;

    @Column(name = "HEADER_LOGO_1", length = 500)
    private String headerLogo1;

    @Column(name = "HEADER_LOGO_2", length = 500)
    private String headerLogo2;

    @Column(name = "FOOTER_LOGO_1", length = 500)
    private String footerLogo1;

    @Column(name = "FOOTER_LOGO_2", length = 500)
    private String footerLogo2;

    @Column(name = "FOOTER_LOGO_3", length = 500)
    private String footerLogo3;

    @Column(name = "FOOTER_LOGO_4", length = 500)
    private String footerLogo4;

    @Column(name = "FOOTER_LOGO_5", length = 500)
    private String footerLogo5;

    @Column(name = "FOOTER_LOGO_6", length = 500)
    private String footerLogo6;

    @Column(name = "PRINT_MIC_SIGN_YN", length = 1)
    private String printMicSignYn;

    @Column(name = "REFRESH_MODE", length = 1)
    private String refreshMode = "M";

    @Column(name = "REFRESH_INTERVAL")
    private LocalDateTime refreshInterval;

    @Column(name = "VIEW_MIG_PAT_HIST", length = 1)
    private String viewMigPatHist = "Y";

    @Column(name = "SEN_DECI_PLACE", length = 1)
    private String senDeciPlace;

    @Column(name = "DEPT_RESTR_QURE", length = 1)
    private String deptRestrQure = "N";

    @Column(name = "SPECIMEN_LENGTH")
    private Integer specimenLength;

    @Column(name = "ORDERING_PRACTITIONER_YN", length = 1)
    private String orderingPractitionerYn;

    @Column(name = "ATTENDING_PRACTITIONER_YN", length = 1)
    private String attendingPractitionerYn;

    @Column(name = "ADMITTING_PRACTITIONER_YN", length = 1)
    private String admittingPractitionerYn;

    @Column(name = "OTHERS_YN", length = 1)
    private String othersYn;

    @Column(name = "OTHERS_TEXT", length = 100)
    private String othersText;

    @Column(name = "LAB_RLT_REP_SAVE_PDF_PATH", length = 1000)
    private String labRltRepSavePdfPath;
}