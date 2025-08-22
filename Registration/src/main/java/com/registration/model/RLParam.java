package com.registration.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_PARAM")
public class RLParam {

    @Id
    @Column(name = "ID", nullable = false, length = 50)
    private Long id;

//    @Column(name = "
//    PARAM_NAME", nullable = false, unique = true)
//    private String paramName;

    @Column(name = "GEN_REFL_PAT_ID_YN")
    private String genReflPatIdYn;

    @Column(name = "NEXT_REFERRAL_PAT_ID")
    private String nextReferralPatId;

    @Column(name = "REFRL_PAT_SERIES")
    private String refRlPatSeries;

    @Column(name = "PATIENT_ID_LENGTH")
    private Integer patientIdLength;

    @Column(name = "USE_LB_PAT_MASTER_YN")
    private String useLbPatMasterYn;

    @Column(name = "GEN_LEADING_ZEROS_YN")
    private String genLeadingZerosYn;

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

    @Column(name = "REPORT_FORMAT")
    private String reportFormat;

    @Column(name = "PRINT_HEALTH_CARD_YN")
    private String printHealthCardYn;

    @Column(name = "SPECIMEN_LENGTH")
    private Integer specimenLength;

    @Column(name = "RACE_ACCEPTED_YN")
    private String raceAcceptedYn;

    @Column(name = "LOW_VALUE_IND")
    private String lowValueInd;

    @Column(name = "HIGH_VALUE_IND")
    private String highValueInd;

    @Column(name = "BT_SECTION_CODE")
    private String btSectionCode;

    @Column(name = "BLOOD_GROUP_TEST")
    private String bloodGroupTest;

    @Column(name = "RHESUS_TEST")
    private String rhesusTest;

    @Column(name = "ANTIBODY_TEST")
    private String antibodyTest;

    @Column(name = "XMATCH_TEST_CODE")
    private String xMatchTestCode;

    @Column(name = "SHIFT_1_START_TIME")
    private String shift1StartTime;

    @Column(name = "SHIFT_2_START_TIME")
    private String shift2StartTime;

    @Column(name = "SHIFT_3_START_TIME")
    private String shift3StartTime;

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

    @Column(name = "SAMPLE_SEQUENCE_TYPE")
    private String sampleSequenceType;

    @Column(name = "BLOCK_SEQUENCE_TYPE")
    private String blockSequenceType;

    @Column(name = "SLIDE_SEQUENCE_TYPE")
    private String slideSequenceType;

    @Column(name = "MAPPED_ALT_ID_FOR_PAT_ID")
    private String mappedAltIdForPatId;

    @Column(name = "PATIENT_NAME_LOCAL_YN")
    private String patientNameLocalYn;

    @Column(name = "PRINT_BUILD_CLIN_HIST_YN")
    private String printBuildClinHistYn;

    @Column(name = "G6PD_TEST")
    private String g6pdTest;

    @Column(name = "SICC_TEST")
    private String siccTest;

    @Column(name = "G6PD_SICC_SECTION_CODE")
    private String g6pdSiccSectionCode;

    @Column(name = "TEST_DESC_FILL_FOR_REPORT")
    private String testDescFillForReport;

    @Column(name = "SUSCEPTIBILITY_ZONE_UNITS")
    private String susceptibilityZoneUnits;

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

    @Column(name = "DEFAULT_VOLUME_UNIT")
    private String defaultVolumeUnit;

    @Column(name = "LINK_ORDER_CATALOG_YN")
    private String linkOrderCatalogYn;

    @Column(name = "HMC_YN")
    private String hmcYn;

    @Column(name = "REQUEST_NUM_PREFIX")
    private String requestNumPrefix;

    @Column(name = "LAST_REQ_NUM_DATETIME")
    private String lastReqNumDatetime;

    @Column(name = "NEXT_REQUEST_NUM")
    private String nextRequestNum;

    @Column(name = "REQUEST_NUM_LENGTH")
    private Integer requestNumLength;

    @Column(name = "ANTIBODY_POS_RESULT")
    private String antibodyPosResult;

    @Column(name = "RH_PHENO_TYPE_TEST")
    private String rhPhenoTypeTest;

    @Column(name = "BLOOD_TYPING_TEST_CODE")
    private String bloodTypingTestCode;

    @Column(name = "ANTIBODY_SCRN_TEST")
    private String antibodyScrnTest;

    @Column(name = "PRINT_TEST_NAME_IN_CONTD_PAGE")
    private String printTestNameInContdPage;

    @Column(name = "PORTAL_ORDER_INTERFACE_YN")
    private String portalOrderInterfaceYn;

    @Column(name = "NEONATE_TEST_CODE")
    private String neonateTestCode;

    @Column(name = "NEONATE_DESC_ON_LABEL")
    private String neonateDescOnLabel;

    @Column(name = "DEBUG_YN")
    private String debugYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private String addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private String modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "RH_GENO_TYPE_TEST")
    private String rhGenoTypeTest;

    @Column(name = "REP_MIC_YN")
    private String repMicYn;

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

    @Column(name = "SPECNO_UNIQUE_IN_ENTPR_YN")
    private String specNoUniqueInEntprYn;

    @Column(name = "RBC_PHENO_TYPE_TEST")
    private String rbcPhenoTypeTest;

}
