package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "MP_PARAM", schema = "IBAEHIS")
public class MpParam {
  @Id
  @Column(name = "MODULE_ID", length = 2)
  private String moduleId;

  @Column(name = "PATIENT_ID_LENGTH", nullable = false)
  private Integer patientIdLength;

  @Column(name = "PATIENT_NO_CTRL", length = 1, nullable = false)
  private String patientNoCtrl;

  @Column(name = "GEN_PAT_SER_GRP", length = 3)
  private String genPatSerGrp;

  @Column(name = "NAT_ID_PAT_SER_GRP", length = 3)
  private String natIdPatSerGrp;

  @Column(name = "ALT_ID_PAT_SER_GRP", length = 3)
  private String altIdPatSerGrp;

  @Column(name = "FAMILY_NO_PAT_SER_GRP", length = 3)
  private String familyNoPatSerGrp;

  @Column(name = "DFLT_PAT_SER_GRP_TYPE", length = 2, nullable = false)
  private String dfltPatSerGrpType;

  @Column(name = "EMEG_PAT_SER_GRP", length = 3)
  private String emegPatSerGrp;

  @Column(name = "NEWBORN_PAT_SER_GRP", length = 3)
  private String newbornPatSerGrp;

  @Column(name = "ACCEPT_NATIONAL_ID_NO_YN", length = 1, nullable = false)
  private String acceptNationalIdNoYn;

  @Column(name = "NAT_ID_LENGTH")
  private Integer natIdLength;

  @Column(name = "NAT_ID_PROMPT", length = 15)
  private String natIdPrompt;

  @Column(name = "NAT_ID_CHK_DIGIT_SCHEME", length = 3)
  private String natIdChkDigitScheme;

  @Column(name = "NAT_ID_CHK_LEN", length = 1)
  private String natIdChkLen;

  @Column(name = "NAT_ID_CHECK_DIGIT_ID", length = 3)
  private String natIdCheckDigitId;

  @Column(name = "NAT_ID_REQD_ALL_SERIES", length = 1)
  private String natIdReqdAllSeries;

  @Column(name = "INVOKE_ROUTINE", length = 1)
  private String invokeRoutine;

  @Column(name = "NAT_DATA_SOURCE_ID", length = 4)
  private String natDataSourceId;

  @Column(name = "ID_CHANGE_ALLOWED_FOR_SERIES", length = 1)
  private String idChangeAllowedForSeries;

  @Column(name = "FAMILY_NO_LINK_YN", length = 1, nullable = false)
  private String familyNoLinkYn;

  @Column(name = "HEAD_PATIENT_NO_USE_YN", length = 1, nullable = false)
  private String headPatientNoUseYn;

  @Column(name = "FAMILY_ORG_ID_ACCEPT_YN", length = 1, nullable = false)
  private String familyOrgIdAcceptYn;

  @Column(name = "CITIZEN_NATIONALITY_CODE", length = 4)
  private String citizenNationalityCode;

  @Column(name = "DEFAULT_RACE_CODE", length = 10)
  private String defaultRaceCode;

  @Column(name = "DFLT_RELGN_CODE", length = 4)
  private String dfltRelgnCode;

  @Column(name = "GENERAL_ALERT_YN", length = 1, nullable = false)
  private String generalAlertYn;

  @Column(name = "SUSPEND_SERVICE_YN", length = 1, nullable = false)
  private String suspendServiceYn;

  @Column(name = "SINGLE_OR_MULTI_FILES_IND", length = 1, nullable = false)
  private String singleOrMultiFilesInd;

  @Column(name = "SEPARATE_FILE_NO_YN", length = 1, nullable = false)
  private String separateFileNoYn;

  @Column(name = "EXT_SYSTEM_INTERFACE_YN", length = 1, nullable = false)
  private String extSystemInterfaceYn;

  @Column(name = "PAT_NAME_AS_MULTIPART_YN", length = 1, nullable = false)
  private String patNameAsMultipartYn;

  @Column(name = "NAME_PREFIX_ACCEPT_YN", length = 1, nullable = false)
  private String namePrefixAcceptYn;

  @Column(name = "NAME_PREFIX_REQD_YN", length = 1, nullable = false)
  private String namePrefixReqdYn;

  @Column(name = "NAME_PREFIX_PROMPT", length = 15)
  private String namePrefixPrompt;

  @Column(name = "FIRST_NAME_ACCEPT_YN", length = 1, nullable = false)
  private String firstNameAcceptYn;

  @Column(name = "FIRST_NAME_REQD_YN", length = 1, nullable = false)
  private String firstNameReqdYn;

  @Column(name = "FIRST_NAME_ORDER")
  private Integer firstNameOrder;

  @Column(name = "FIRST_NAME_PROMPT", length = 15)
  private String firstNamePrompt;

  @Column(name = "SECOND_NAME_ACCEPT_YN", length = 1, nullable = false)
  private String secondNameAcceptYn;

  @Column(name = "SECOND_NAME_REQD_YN", length = 1, nullable = false)
  private String secondNameReqdYn;

  @Column(name = "SECOND_NAME_ORDER")
  private Integer secondNameOrder;

  @Column(name = "SECOND_NAME_PROMPT", length = 15)
  private String secondNamePrompt;

  @Column(name = "THIRD_NAME_ACCEPT_YN", length = 1, nullable = false)
  private String thirdNameAcceptYn;

  @Column(name = "THIRD_NAME_REQD_YN", length = 1, nullable = false)
  private String thirdNameReqdYn;

  @Column(name = "THIRD_NAME_ORDER")
  private Integer thirdNameOrder;

  @Column(name = "THIRD_NAME_PROMPT", length = 15)
  private String thirdNamePrompt;

  @Column(name = "FAMILY_NAME_ACCEPT_YN", length = 1, nullable = false)
  private String familyNameAcceptYn;

  @Column(name = "FAMILY_NAME_REQD_YN", length = 1, nullable = false)
  private String familyNameReqdYn;

  @Column(name = "FAMILY_NAME_ORDER")
  private Integer familyNameOrder;

  @Column(name = "FAMILY_NAME_PROMPT", length = 15)
  private String familyNamePrompt;

  @Column(name = "FAMILY_NAME_PREFIX_YN", length = 1, nullable = false)
  private String familyNamePrefixYn;

  @Column(name = "FAMILY_NO_PROMPT", length = 15)
  private String familyNoPrompt;

  @Column(name = "NAME_SUFFIX_ACCEPT_YN", length = 1, nullable = false)
  private String nameSuffixAcceptYn;

  @Column(name = "NAME_SUFFIX_REQD_YN", length = 1, nullable = false)
  private String nameSuffixReqdYn;

  @Column(name = "NAME_SUFFIX_PROMPT", length = 15)
  private String nameSuffixPrompt;

  @Column(name = "NAMES_IN_OTH_LANG_YN", length = 1, nullable = false)
  private String namesInOthLangYn;

  @Column(name = "NAME_PREFIX_LOC_LANG_PROMPT", length = 15)
  private String namePrefixLocLangPrompt;

  @Column(name = "FIRST_NAME_LOC_LANG_PROMPT", length = 15)
  private String firstNameLocLangPrompt;

  @Column(name = "SECOND_NAME_LOC_LANG_PROMPT", length = 15)
  private String secondNameLocLangPrompt;

  @Column(name = "THIRD_NAME_LOC_LANG_PROMPT", length = 15)
  private String thirdNameLocLangPrompt;

  @Column(name = "FAMILY_NAME_LOC_LANG_PROMPT", length = 15)
  private String familyNameLocLangPrompt;

  @Column(name = "NAME_SUFFIX_LOC_LANG_PROMPT", length = 15)
  private String nameSuffixLocLangPrompt;

  @Column(name = "MAX_PATIENT_AGE")
  private Integer maxPatientAge;

  @Column(name = "NAME_DERVN_LOGIC", length = 100, nullable = false)
  private String nameDervnLogic;

  @Column(name = "NAME_DERVN_LOGIC_OTH_LANG", length = 100)
  private String nameDervnLogicOthLang;

  @Column(name = "DFLT_SNDX_TYPE", length = 1)
  private String dfltSndxType;

  @Column(name = "DFLT_CODED_PSEUDO_NAME", length = 40)
  private String dfltCodedPseudoName;

  @Column(name = "ETHNIC_SNDX_TYPE", length = 1)
  private String ethnicSndxType;

  @Column(name = "ALT_ID1_TYPE", length = 4, nullable = false)
  private String altId1Type;

  @Column(name = "ALT_ID1_LENGTH")
  private Integer altId1Length;

  @Column(name = "ALT_ID1_CHK_DIGIT_SCHEME", length = 3)
  private String altId1ChkDigitScheme;

  @Column(name = "ALT_ID1_REQD_YN", length = 1, nullable = false)
  private String altId1ReqdYn;

  @Column(name = "ALT_ID1_UNIQUE_YN", length = 1, nullable = false)
  private String altId1UniqueYn;

  @Column(name = "ALT_ID1_EXP_WARN_YN", length = 1, nullable = false)
  private String altId1ExpWarnYn;

  @Column(name = "ALT_ID1_EXP_GRACE_DAYS")
  private Integer altId1ExpGraceDays;

  @Column(name = "ALT_ID1_ACCEPT_OTH_PAT_SER_YN", length = 1, nullable = false)
  private String altId1AcceptOthPatSerYn;

  @Column(name = "ALT_ID1_ACCEPT_ALPHANUMERIC_YN", length = 1, nullable = false)
  private String altId1AcceptAlphanumericYn;

  @Column(name = "ALT_ID1_ROUTINE_YN", length = 1, nullable = false)
  private String altId1RoutineYn;

  @Column(name = "ALT_ID1_DATA_SOURCE_ID", length = 4)
  private String altId1DataSourceId;

  @Column(name = "ALT_ID1_ADV_ALERT_REQD_YN", length = 1, nullable = false)
  private String altId1AdvAlertReqdYn;

  @Column(name = "ALT_ID1_ADV_ALERT_DAYS")
  private Integer altId1AdvAlertDays;

  @Column(name = "ALT_ID1_LEN_VALIDATION_YN", length = 1, nullable = false)
  private String altId1LenValidationYn;

  @Column(name = "ALT_ID1_EXP_DATE_ACCEPT_YN", length = 1, nullable = false)
  private String altId1ExpDateAcceptYn;

  @Column(name = "ALT_ID2_TYPE", length = 4)
  private String altId2Type;

  @Column(name = "ALT_ID2_LENGTH")
  private Integer altId2Length;

  @Column(name = "NAME_DERVN_LOGIC_LONG", length = 100)
  private String nameDervnLogicLong;

  @Column(name = "NAME_DERVN_LOGIC_OTH_LANG_LONG", length = 100)
  private String nameDervnLogicOthLangLong;

  @Column(name = "ALLOW_EXT_NB_REGN_WITHIN_DAYS")
  private Integer allowExtNbRegnWithinDays;

  @Column(name = "ADDED_BY_ID", length = 30, nullable = false)
  private String addedById;

  @Column(name = "ADDED_DATE", nullable = false)
  private LocalDate addedDate;

  @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
  private String addedFacilityId;

  @Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
  private String modifiedById;

  @Column(name = "MODIFIED_DATE", nullable = false)
  private LocalDate modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
  private String modifiedFacilityId;
  @Column(name = "NAME_PFX_REQD_FOR_ORG_MEM_YN", length = 1, nullable = false)
  private String namePfxReqdForOrgMemYn;

  @Column(name = "GEN_PID_USING_AID1_RULE_YN", length = 1, nullable = false)
  private String genPidUsingAid1RuleYn;

  @Column(name = "NAT_ID_ACCEPT_ALPHANUMERIC_YN", length = 1, nullable = false)
  private String natIdAcceptAlphanumericYn;

  @Column(name = "CREATE_FILE_YN", length = 1, nullable = false)
  private String createFileYn;

  @Column(name = "RACE_REQUIRED_YN", length = 1, nullable = false)
  private String raceRequiredYn;

  @Column(name = "DISPLAY_NEW_BORN_AGE_IN_HRS")
  private Integer displayNewBornAgeInHrs;

  @Column(name = "SINGLE_PATIENT_NUMBERING_YN", length = 1, nullable = false)
  private String singlePatientNumberingYn;

  @Column(name = "PAT_SER_GRP_HIST_YN", length = 1, nullable = false)
  private String patSerGrpHistYn;

  @Column(name = "SINGLE_STAGE_NB_REG_APPL_YN", length = 1, nullable = false)
  private String singleStageNbRegApplYn;

  @Column(name = "NB_FATHER_NAME_MANDATORY_YN", length = 1, nullable = false)
  private String nbFatherNameMandatoryYn;

  @Column(name = "DATA_UPD_ALLOWED_AFT_FINAL_YN", length = 1, nullable = false)
  private String dataUpdAllowedAftFinalYn;

  @Column(name = "ACCEPT_NAMES_FOR_LIVE_BIRTH_YN", length = 1, nullable = false)
  private String acceptNamesForLiveBirthYn;

  @Column(name = "DFLT_RACE_NAT_SETUP_NB_AS_PER", length = 1, nullable = false)
  private String dfltRaceNatSetupNbAsPer;

  @Column(name = "STILL_BORN_PREFIX", length = 40)
  private String stillBornPrefix;

  @Column(name = "NB_DFLT_RELNSHIP_CODE", length = 4)
  private String nbDfltRelnshipCode;

  @Column(name = "PAT_PHOTO_RENEWAL_ALERT_DAYS")
  private Integer patPhotoRenewalAlertDays;

  @Column(name = "ROUND_DOB_ESTD_AGE", length = 1, nullable = false)
  private String roundDobEstdAge;

  @Column(name = "SUB_MULTI_BIRTH_HW", length = 1, nullable = false)
  private String subMultiBirthHw;

  @Column(name = "MULTI_FILES_IN_SAME_FS_LOCN_YN", length = 1, nullable = false)
  private String multiFilesInSameFsLocnYn;

  @Column(name = "CANCEL_ONLY_FOR_MO_PATIENTS_YN", length = 1, nullable = false)
  private String cancelOnlyForMoPatientsYn;

  @Column(name = "CANCEL_CUT_OFF_PERIOD_IN_DAYS")
  private Integer cancelCutOffPeriodInDays;

  @Column(name = "CANCEL_REASON_CODE", length = 8)
  private String cancelReasonCode;

  @Column(name = "PAT_SEARCH_DFLT_TAB", length = 1, nullable = false)
  private String patSearchDfltTab;

  @Column(name = "COUNTRY_REQD_YN", length = 1, nullable = false)
  private String countryReqdYn;

  @Column(name = "REGION_REQD_YN", length = 1, nullable = false)
  private String regionReqdYn;

  @Column(name = "MOBILE_NO_REQD_YN", length = 1, nullable = false)
  private String mobileNoReqdYn;

  @Column(name = "OLD_FILE_NO_YN", length = 1, nullable = false)
  private String oldFileNoYn;

  @Column(name = "EMAIL_ID_REQD_YN", length = 1, nullable = false)
  private String emailIdReqdYn;

  @Column(name = "PAT_SER_ACCESS_BY_USER_YN", length = 1, nullable = false)
  private String patSerAccessByUserYn;

  @Column(name = "NB_MOTHER_DTLS_UPDATE_YN", length = 1, nullable = false)
  private String nbMotherDtlsUpdateYn;

  @Column(name = "UPT_CONTACT_DTLS_OA_YN", length = 1, nullable = false)
  private String uptContactDtlsOaYn;

  @Column(name = "ALT_ID2_ACCEPT_ALPHANUMERIC_YN", length = 1, nullable = false)
  private String altId2AcceptAlphanumericYn;

  @Column(name = "ALT_ID3_ACCEPT_ALPHANUMERIC_YN", length = 1, nullable = false)
  private String altId3AcceptAlphanumericYn;

  @Column(name = "ALT_ID4_ACCEPT_ALPHANUMERIC_YN", length = 1, nullable = false)
  private String altId4AcceptAlphanumericYn;

  @Column(name = "ALT_ID2_CHNG_ALLOWED_YN", length = 1, nullable = false)
  private String altId2ChngAllowedYn;

  @Column(name = "ALT_ID3_CHNG_ALLOWED_YN", length = 1, nullable = false)
  private String altId3ChngAllowedYn;

  @Column(name = "ALT_ID4_CHNG_ALLOWED_YN", length = 1, nullable = false)
  private String altId4ChngAllowedYn;

  @Column(name = "ALT_ID2_ACCEPT_OTH_PAT_SER_YN", length = 1, nullable = false)
  private String altId2AcceptOthPatSerYn;

  @Column(name = "ALT_ID3_ACCEPT_OTH_PAT_SER_YN", length = 1, nullable = false)
  private String altId3AcceptOthPatSerYn;

  @Column(name = "ALT_ID4_ACCEPT_OTH_PAT_SER_YN", length = 1, nullable = false)
  private String altId4AcceptOthPatSerYn;

  @Column(name = "ALT_ID1_PAT_SCH_EXACT_YN", length = 1, nullable = false)
  private String altId1PatSchExactYn;

  @Column(name = "ALT_ID2_PAT_SCH_EXACT_YN", length = 1, nullable = false)
  private String altId2PatSchExactYn;

  @Column(name = "ALT_ID3_PAT_SCH_EXACT_YN", length = 1, nullable = false)
  private String altId3PatSchExactYn;

  @Column(name = "ALT_ID4_PAT_SCH_EXACT_YN", length = 1, nullable = false)
  private String altId4PatSchExactYn;

  @Column(name = "UPD_PAT_DTLS_REFERRAL_YN", length = 1, nullable = false)
  private String updPatDtlsReferralYn;

  @Column(name = "DISP_CANCEL_PREV_ENC_YN", length = 1, nullable = false)
  private String dispCancelPrevEncYn;

  @Column(name = "RELIGION_REQD_YN", length = 1, nullable = false)
  private String religionReqdYn;

  @Column(name = "OTHER_ALT_NO_YN", length = 1, nullable = false)
  private String otherAltNoYn;

  @Column(name = "MAR_STATUS_YN", length = 1, nullable = false)
  private String marStatusYn;

  @Column(name = "RESIDENCE_DESC_YN", length = 1, nullable = false)
  private String residenceDescYn;

  @Column(name = "STATUS_DESC_YN", length = 1, nullable = false)
  private String statusDescYn;

  @Column(name = "RACE_YN", length = 1, nullable = false)
  private String raceYn;

  @Column(name = "RELIGION_YN", length = 1, nullable = false)
  private String religionYn;

  @Column(name = "ETHNICITY_YN", length = 1, nullable = false)
  private String ethnicityYn;

  @Column(name = "REGN_DATE_TIME_YN", length = 1, nullable = false)
  private String regnDateTimeYn;

  @Column(name = "NEXT_OF_KIN_HIST_YN", length = 1, nullable = false)
  private String nextOfKinHistYn;

  @Column(name = "FIRST_NOTIFY_HIST_YN", length = 1, nullable = false)
  private String firstNotifyHistYn;

  @Column(name = "AADHAR_CONFIG_ENABLED_YN", length = 1)
  private String aadharConfigEnabledYn;

  @Column(name = "AADHAR_OPTION_VALUE", length = 20)
  private String aadharOptionValue;

  @Column(name = "ALT_ID1_ALPHANUM_VALIDATE_YN", length = 1, nullable = false)
  private String altId1AlphanumValidateYn;

  @Column(name = "ALT_ID2_ALPHANUM_VALIDATE_YN", length = 1, nullable = false)
  private String altId2AlphanumValidateYn;

  @Column(name = "ALT_ID3_ALPHANUM_VALIDATE_YN", length = 1, nullable = false)
  private String altId3AlphanumValidateYn;

  @Column(name = "ALT_ID4_ALPHANUM_VALIDATE_YN", length = 1, nullable = false)
  private String altId4AlphanumValidateYn;

  @Column(name = "CONTACT1_NO_YN", length = 1, nullable = false)
  private String contact1NoYn;

  @Column(name = "CONTACT2_NO_YN", length = 1, nullable = false)
  private String contact2NoYn;

  @Column(name = "POSTAL_CD_REQD_YN", length = 1, nullable = false)
  private String postalCdReqdYn;

  @Column(name = "AREA_REQD_YN", length = 1, nullable = false)
  private String areaReqdYn;

  @Column(name = "AGE_NOT_CONSIDER_NATID")
  private Integer ageNotConsiderNatid;

  @Column(name = "UHID_VALID_DAYS")
  private Integer uhidValidDays;

  @Column(name = "AGE_NOT_CONSIDER_NATID_ALTID")
  private Integer ageNotConsiderNatidAltid;

  @Column(name = "PAT_CATEGORY_REQD_YN", length = 1, nullable = false)
  private String patCategoryReqdYn;

  @Column(name = "TOWN_REQD_YN", length = 1, nullable = false)
  private String townReqdYn;

  @Column(name = "NAME_PREFIX_UNKNOWN_NB", length = 40)
  private String namePrefixUnknownNb;

  @Column(name = "NAME_DERVN_LOGIC_NB", length = 100)
  private String nameDervnLogicNb;

  @Column(name = "NAME_DERVN_LOGIC_NB_SB", length = 100)
  private String nameDervnLogicNbSb;

  @Column(name = "DFT_NATIONAL_ID", length = 20)
  private String dftNationalId;

  @Column(name = "BIOMETRIC_AUTHENTICATION_YN", length = 1)
  private String biometricAuthenticationYn;

  @Column(name = "ENBL_DEATH_REG_FORM_DECEASED", length = 1)
  private String enblDeathRegFormDeceased;

  @Column(name = "MOD_BIRTH_REG_APPL_YN", length = 1)
  private String modBirthRegApplYn;

  @Column(name = "LENGTH_OF_BABY_YN", length = 1)
  private String lengthOfBabyYn;

  @Column(name = "HEAD_CIRCUMFERENCE_OF_BABY_YN", length = 1)
  private String headCircumferenceOfBabyYn;

  @Column(name = "MANDATE_FIRST_NEWBORN_YN", length = 1)
  private String mandateFirstNewbornYn;

  @Column(name = "MANDATE_FIRST_NEWBORN_IP_YN", length = 1)
  private String mandateFirstNewbornIpYn;

  @Column(name = "MANDATE_FIRST_NEWBORN_AE_YN", length = 1)
  private String mandateFirstNewbornAeYn;

  @Column(name = "MANDATE_SECOND_NEWBORN_YN", length = 1)
  private String mandateSecondNewbornYn;

  @Column(name = "MANDATE_SECOND_NEWBORN_IP_YN", length = 1)
  private String mandateSecondNewbornIpYn;

  @Column(name = "MANDATE_SECOND_NEWBORN_AE_YN", length = 1)
  private String mandateSecondNewbornAeYn;

  @Column(name = "MANDATE_THIRD_NEWBORN_YN", length = 1)
  private String mandateThirdNewbornYn;

  @Column(name = "MANDATE_THIRD_NEWBORN_IP_YN", length = 1)
  private String mandateThirdNewbornIpYn;

  @Column(name = "MANDATE_THIRD_NEWBORN_AE_YN", length = 1)
  private String mandateThirdNewbornAeYn;

  @Column(name = "MAND_ANTENATAL_NEWBORN_YN", length = 1)
  private String mandAntenatalNewbornYn;

  @Column(name = "MAND_ANTENATAL_NEWBORN_IP_YN", length = 1)
  private String mandAntenatalNewbornIpYn;

  @Column(name = "MAND_ANTENATAL_NEWBORN_AE_YN", length = 1)
  private String mandAntenatalNewbornAeYn;

  @Column(name = "DFLT_FATHER_FAMILY_NAME_PROMPT", length = 99)
  private String dfltFatherFamilyNamePrompt;

  @Column(name = "DFLT_FATHER_THIRD_NAME_PROMPT", length = 99)
  private String dfltFatherThirdNamePrompt;

  @Column(name = "DFLT_FATHER_SECOND_NAME_PROMPT", length = 99)
  private String dfltFatherSecondNamePrompt;

  @Column(name = "DFLT_FATHER_FIRST_NAME_PROMPT", length = 99)
  private String dfltFatherFirstNamePrompt;

  @Column(name = "ENABLE_MARITAL_STATUS", length = 1)
  private String enableMaritalStatus;

  @Column(name = "START_ID_WITH", length = 4)
  private String startIdWith;
  @Column(name = "ALT_ID1_START_WITH", length = 4)
  private String altId1StartWith;

  @Column(name = "ALT_ID2_START_WITH", length = 4)
  private String altId2StartWith;

  @Column(name = "ALT_ID3_START_WITH", length = 4)
  private String altId3StartWith;

  @Column(name = "ALT_ID4_START_WITH", length = 4)
  private String altId4StartWith;
  @Column(name = "DFLT_ADDR_TYPE1", length = 4)
  private String dfltAddrType1;

  @Column(name = "DFLT_ADDR_TYPE2", length = 4)
  private String dfltAddrType2;

  @Column(name = "DFLT_ADDR_TYPE3", length = 4)
  private String dfltAddrType3;

  @Column(name = "DFLT_ADDR_TYPE4", length = 4)
  private String dfltAddrType4;

  @Column(name = "DFLT_ADDR_TYPE5", length = 4)
  private String dfltAddrType5;

  @Column(name = "DFLT_CONTACT_MODE1", length = 4)
  private String dfltContactMode1;

  @Column(name = "DFLT_CONTACT_MODE2", length = 4)
  private String dfltContactMode2;

  @Column(name = "DFLT_CONTACT_MODE3", length = 4)
  private String dfltContactMode3;

  @Column(name = "DFLT_CONTACT_MODE4", length = 4)
  private String dfltContactMode4;

  @Column(name = "DFLT_CONTACT_MODE5", length = 4)
  private String dfltContactMode5;

  @Column(name = "NB_MALE_RELNSHIP", length = 4)
  private String nbMaleRelnship;

  @Column(name = "NB_FEMALE_RELNSHIP", length = 4)
  private String nbFemaleRelnship;

  @Column(name = "NB_UNKNOWN_RELNSHIP", length = 4)
  private String nbUnknownRelnship;

  @Column(name = "DFLT_DOC1_TYPE", length = 4)
  private String dfltDoc1Type;

  @Column(name = "DFLT_DOC2_TYPE", length = 4)
  private String dfltDoc2Type;

  @Column(name = "DFLT_DOC3_TYPE", length = 4)
  private String dfltDoc3Type;

  @Column(name = "DFLT_DOC4_TYPE", length = 4)
  private String dfltDoc4Type;

  @Column(name = "DFLT_DOC5_TYPE", length = 4)
  private String dfltDoc5Type;

  @Column(name = "ORG_MEMBER_RELATIONSHIP_CODE", length = 4)
  private String orgMemberRelationshipCode;

  @Column(name = "ADDL_FIELD1_PROMPT", length = 15)
  private String addlField1Prompt;

  @Column(name = "ADDL_FIELD2_PROMPT", length = 15)
  private String addlField2Prompt;

  @Column(name = "ADDL_FIELD3_PROMPT", length = 15)
  private String addlField3Prompt;

  @Column(name = "ADDL_FIELD4_PROMPT", length = 15)
  private String addlField4Prompt;

  @Column(name = "ADDL_FIELD5_PROMPT", length = 15)
  private String addlField5Prompt;

  @Column(name = "ALT_ID3_TYPE", length = 4)
  private String altId3Type;

  @Column(name = "ALT_ID4_TYPE", length = 4)
  private String altId4Type;

  @Column(name = "ALT_ID2_CHK_DIGIT_SCHEME", length = 3)
  private String altId2ChkDigitScheme;

  @Column(name = "ALT_ID3_CHK_DIGIT_SCHEME", length = 3)
  private String altId3ChkDigitScheme;

  @Column(name = "ALT_ID4_CHK_DIGIT_SCHEME", length = 3)
  private String altId4ChkDigitScheme;
  @Column(name = "ALT_ID1_CHNG_ALLOWED_YN", length = 1, nullable = false)
  private String altId1ChngAllowedYn;

  @Column(name = "ACCEPT_PW_IN_CHNG_PAT_DTL_YN", length = 1, nullable = false)
  private String acceptPwInChngPatDtlYn;

  @Column(name = "NAME_PREFIX_LENGTH")
  private Integer namePrefixLength;

  @Column(name = "FIRST_NAME_LENGTH")
  private Integer firstNameLength;

  @Column(name = "SECOND_NAME_LENGTH")
  private Integer secondNameLength;

  @Column(name = "THIRD_NAME_LENGTH")
  private Integer thirdNameLength;

  @Column(name = "FAMILY_NAME_LENGTH")
  private Integer familyNameLength;

  @Column(name = "NAME_SUFFIX_LENGTH")
  private Integer nameSuffixLength;

  @Column(name = "DFLT_PATIENT_NAME", length = 15)
  private String dfltPatientName;

  @Column(name = "DFLT_LANGUAGE_ID", length = 2)
  private String dfltLanguageId;

  @Column(name = "INV_PAT_SEARCH_IN_REG_PAT_YN", length = 1, nullable = false)
  private String invPatSearchInRegPatYn;
} 