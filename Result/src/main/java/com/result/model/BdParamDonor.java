package com.result.model;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;


@Data
@Entity
@Table(name = "BD_PARAM")
public class BdParamDonor {
	
	@Id
	@Column(name = "ID")
	private Long id;

    @Column(name = "GEN_DONOR_NO_YN")
    private String genDonorNoYn;

    @Column(name = "DONOR_NO_LENGTH")
    private Integer donorNoLength;

    @Column(name = "DONOR_NO_PREFIX")
    private String donorNoPrefix;

    @Column(name = "DONOR_NEXT_NUM")
    private Long donorNextNum;

    @Column(name = "RECALL_LETTER_TEXT")
    private String recallLetterText;

    @Column(name = "THANK_LETTER_TEXT")
    private String thankLetterText;

    @Column(name = "CAMPAIGN_LETTER_TEXT")
    private String campaignLetterText;

    @Column(name = "COUNSELING_LETTER_TEXT")
    private String counselingLetterText;

    @Column(name = "RECALL_LETTER_LOC_LANG")
    private String recallLetterLocLang;

    @Column(name = "THANK_LETTER_LOC_LANG")
    private String thankLetterLocLang;

    @Column(name = "CAMPAIGN_LETTER_LOC_LANG")
    private String campaignLetterLocLang;

    @Column(name = "COUNSELING_LETTER_LOC_LANG")
    private String counselingLetterLocLang;

    @Column(name = "INTERFACE_TO_LAB")
    private String interfaceToLab;

    @Column(name = "INTERFACE_TO_BT")
    private String interfaceToBt;

    @Column(name = "INTERFACE_TO_BL")
    private String interfaceToBl;

    @Column(name = "DEFAULT_COLL_CENTRE")
    private String defaultCollCentre;

    @Column(name = "DEFAULT_CONS_CODE")
    private String defaultConsCode;

    @Column(name = "DEFAULT_SRC_CODE")
    private String defaultSrcCode;

    @Column(name = "REFERRAL_NEXT_NUM")
    private Long referralNextNum;

    @Column(name = "REPEAT_DONATION_MALE")
    private Integer repeatDonationMale;

    @Column(name = "REPEAT_DONATION_FEMALE")
    private Integer repeatDonationFemale;

    @Column(name = "REPEAT_DONATION_UNIT")
    private String repeatDonationUnit;

    @Column(name = "MIN_WGT_MALE_DONATION")
    private Integer minWgtMaleDonation;

    @Column(name = "MIN_WGT_FEMALE_DONATION")
    private Integer minWgtFemaleDonation;

    @Column(name = "WEIGHT_UNIT")
    private String weightUnit;

    @Column(name = "MIN_TEMP_MALE_DONATION")
    private Integer minTempMaleDonation;

    @Column(name = "MAX_TEMP_MALE_DONATION")
    private Integer maxTempMaleDonation;

    @Column(name = "MIN_TEMP_FEMALE_DONATION")
    private Integer minTempFemaleDonation;

    @Column(name = "MAX_TEMP_FEMALE_DONATION")
    private Integer maxTempFemaleDonation;

    @Column(name = "TEMPERATURE_UNIT")
    private String temperatureUnit;

    @Column(name = "PULSE_MALE")
    private String pulseMale;

    @Column(name = "PULSE_FEMALE")
    private String pulseFemale;

    @Column(name = "PULSE_UNIT")
    private String pulseUnit;

    @Column(name = "LOW_BP_MALE")
    private Integer lowBpMale;

    @Column(name = "HIGH_BP_MALE")
    private Integer highBpMale;

    @Column(name = "LOW_BP_FEMALE")
    private Integer lowBpFemale;

    @Column(name = "HIGH_BP_FEMALE")
    private Integer highBpFemale;

    @Column(name = "BP_UNIT")
    private String bpUnit;

    @Column(name = "AUTOLOG_FATE_CODE")
    private String autologFateCode;

    @Column(name = "MIN_AGE_FOR_MALE")
    private Integer minAgeForMale;

    @Column(name = "MAX_AGE_FOR_MALE")
    private Integer maxAgeForMale;

    @Column(name = "MIN_AGE_FOR_FEMALE")
    private Integer minAgeForFemale;

    @Column(name = "MAX_AGE_FOR_FEMALE")
    private Integer maxAgeForFemale;

    @Column(name = "MIN_PULSE_MALE")
    private Integer minPulseMale;

    @Column(name = "MAX_PULSE_MALE")
    private Integer maxPulseMale;

    @Column(name = "MIN_PULSE_FEMALE")
    private Integer minPulseFemale;

    @Column(name = "MAX_PULSE_FEMALE")
    private Integer maxPulseFemale;

    @Column(name = "MIN_HB_VALUE_FOR_MALE")
    private Double minHbValueForMale;

    @Column(name = "MIN_HB_VALUE_FOR_FEMALE")
    private Double minHbValueForFemale;

    @Column(name = "HB_UNIT")
    private String hbUnit;

    @Column(name = "USE_BLD_BAG_OR_DIRECT_RULE_YN")
    private String useBldBagOrDirectRuleYn;

    @Column(name = "USE_RAW_PROD_UNIT_FOR_COMP_YN")
    private String useRawProdUnitForCompYn;

    @Column(name = "REPEAT_DON_APHERESIS_MALE")
    private Integer repeatDonApheresisMale;

    @Column(name = "REPEAT_DON_APHERESIS_FEMALE")
    private Integer repeatDonApheresisFemale;

    @Column(name = "REPEAT_DON_APHERESIS_UNIT")
    private String repeatDonApheresisUnit;

    @Column(name = "REJECT_CODE_FOR_BLOOD_BAG")
    private String rejectCodeForBloodBag;

    @Column(name = "ORDER_BY_CATEGORY_YN")
    private String orderByCategoryYn;

    @Column(name = "DEFAULT_UNITS_FOR_WEIGHT")
    private String defaultUnitsForWeight;

    @Column(name = "SCREEN_BLOOD_BAG_ON_REJECT_YN")
    private String screenBloodBagOnRejectYn;

    @Column(name = "RECALL_DONOR_ON_REJECT_YN")
    private String recallDonorOnRejectYn;

    @Column(name = "DURATION_LIMIT_RECALL_DONOR")
    private Integer durationLimitRecallDonor;

    @Column(name = "DURATION_LIMIT_UNIT")
    private String durationLimitUnit;

    @Column(name = "APPVD_STORAGE_LOC")
    private String appvdStorageLoc;

    @Column(name = "REJCTD_STORAGE_LOC")
    private String rejctdStorageLoc;

    @Column(name = "MOBILE_DRV_ITMS_RCV_SEQ")
    private String mobileDrvItmsRcvSeq;

    @Column(name = "RECALL_SCREEN_LETTER_TEXT")
    private String recallScreenLetterText;

    @Column(name = "SCREEN_DONOR_ID")
    private String screenDonorId;

    @Column(name = "AM_DM_UNIT_PREFIX")
    private String amDmUnitPrefix;

    @Column(name = "AM_DM_UNIT_DATE")
    private Date amDmUnitDate;

    @Column(name = "AM_DM_UNIT_NO")
    private Integer amDmUnitNo;

    @Column(name = "AM_DM_SCRN_PRODUCT_CODE")
    private String amDmScrnProductCode;

    @Column(name = "TRANSFER_DIRECTLY_TO_BT")
    private String transferDirectlyToBt;

    @Column(name = "TRANSFER_FATE_CODE")
    private String transferFateCode;

    @Column(name = "SCREEN_REACTIVE_TESTS_ONLY_YN")
    private String screenReactiveTestsOnlyYn;
    @Column(name = "MAX_WGT_MALE_DONATION")
    private Integer maxWgtMaleDonation;

    @Column(name = "MAX_WGT_FEMALE_DONATION")
    private Integer maxWgtFemaleDonation;

    @Column(name = "MAX_LOW_BP_MALE")
    private Integer maxLowBpMale;

    @Column(name = "MAX_LOW_BP_FEMALE")
    private Integer maxLowBpFemale;

    @Column(name = "MAX_HIGH_BP_MALE")
    private Integer maxHighBpMale;

    @Column(name = "MAX_HIGH_BP_FEMALE")
    private Integer maxHighBpFemale;

    @Column(name = "MAX_HB_VALUE_FOR_MALE")
    private BigDecimal maxHbValueForMale;

    @Column(name = "MAX_HB_VALUE_FOR_FEMALE")
    private BigDecimal maxHbValueForFemale;

    @Column(name = "ADD_COMP_DIRECT_TO_BT")
    private String addCompDirectToBt;

    @Column(name = "CANCEL_CODE_FOR_LETTING")
    private String cancelCodeForLetting;

    @Column(name = "USE_ISBT_NUMBERING_YN")
    private String useIsbtNumberingYn;

    @Column(name = "PRINT_BLOOD_BAG_LABELS_YN")
    private String printBloodBagLabelsYn;

    @Column(name = "NO_OF_LABELS")
    private Integer noOfLabels;

    @Column(name = "LETTING_UNIT_NO_GEN_YN")
    private String lettingUnitNoGenYn;

    @Column(name = "LETTING_UNIT_NO_LENGTH")
    private Integer lettingUnitNoLength;

    @Column(name = "LETTING_UNIT_NO_PREFIX")
    private String lettingUnitNoPrefix;

    @Column(name = "LETTING_UNIT_NEXT_NUM")
    private Integer lettingUnitNextNum;

    @Column(name = "LETTING_NO_OF_LABELS")
    private Integer lettingNoOfLabels;

    @Column(name = "PROCESS_BLD_UNITS_IND")
    private String processBldUnitsInd;

    @Column(name = "PRINT_COMP_BAG_LABEL_YN")
    private String printCompBagLabelYn;

    @Column(name = "SCAN_LABEL_COMP_IN_STOCK_YN")
    private String scanLabelCompInStockYn;

    @Column(name = "CONSENT_LETTER_TEXT")
    private String consentLetterText;

    @Column(name = "CONSENT_LETTER_LOC_LANG")
    private String consentLetterLocLang;

    @Column(name = "CENTRE_CODE_POOLED")
    private String centreCodePooled;

    @Column(name = "RECALL_SCREEN_LETTER_LOC_LANG")
    private String recallScreenLetterLocLang;

    @Column(name = "MAX_ACC_BLDNG_TM_INT")
    private Integer maxAccBldngTmInt;

    @Column(name = "MAX_ACC_BLDNG_TM_INT_UNITS")
    private String maxAccBldngTmIntUnits;

    @Column(name = "BLEEDING_INTERVAL")
    private Integer bleedingInterval;

    @Column(name = "BLEEDING_INTERVAL_UNIT")
    private String bleedingIntervalUnit;

    @Column(name = "ISBT_UNIT_NO_LENGTH")
    private Integer isbtUnitNoLength;

    @Column(name = "INITIAL_BLGRP_BLANK_YN")
    private String initialBlgrpBlankYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "DISPLAY_DONOR_NOTES_YN")
    private String displayDonorNotesYn;

    @Column(name = "OVERRIDE_BLDGRP_CONFM_REQD_YN")
    private String overrideBldgrpConfmReqdYn;

    @Column(name = "BYPASS_QSTNNR_ALLOGENIC_YN")
    private String bypassQstnnrAllogenicYn;

    @Column(name = "BYPASS_QSTNNR_AUTOLOGOUS_YN")
    private String bypassQstnnrAutologousYn;

    @Column(name = "BYPASS_QSTNNR_BLOODLETTING_YN")
    private String bypassQstnnrBloodlettingYn;

    @Column(name = "WEIGHT_MNDTRY_FOR_ALLGNC_YN")
    private String weightMndtryForAllgncYn;

    @Column(name = "TEMP_MNDTRY_FOR_ALLGNC_YN")
    private String tempMndtryForAllgncYn;

    @Column(name = "SYSTOLIC_MNDTRY_FOR_ALLGNC_YN")
    private String systolicMndtryForAllgncYn;

    @Column(name = "PULSE_MNDTRY_FOR_ALLGNC_YN")
    private String pulseMndtryForAllgncYn;

    @Column(name = "HB_VALUE_MNDTRY_FOR_ALLGNC_YN")
    private String hbValueMndtryForAllgncYn;

    @Column(name = "WEIGHT_MNDTRY_FOR_AUTLGS_YN")
    private String weightMndtryForAutlgsYn;

    @Column(name = "TEMP_MNDTRY_FOR_AUTLGS_YN")
    private String tempMndtryForAutlgsYn;

    @Column(name = "SYSTOLIC_MNDTRY_FOR_AUTLGS_YN")
    private String systolicMndtryForAutlgsYn;

    @Column(name = "PULSE_MNDTRY_FOR_AUTLGS_YN")
    private String pulseMndtryForAutlgsYn;

    @Column(name = "HB_VALUE_MNDTRY_FOR_AUTLGS_YN")
    private String hbValueMndtryForAutlgsYn;

    @Column(name = "WEIGHT_MNDTRY_FOR_BLDLTG_YN")
    private String weightMndtryForBldltgYn;

    @Column(name = "TEMP_MNDTRY_FOR_BLDLTG_YN")
    private String tempMndtryForBldltgYn;

    @Column(name = "SYSTOLIC_MNDTRY_FOR_BLDLTG_YN")
    private String systolicMndtryForBldltgYn;

    @Column(name = "PULSE_MNDTRY_FOR_BLDLTG_YN")
    private String pulseMndtryForBldltgYn;

    @Column(name = "HB_VALUE_MNDTRY_FOR_BLDLTG_YN")
    private String hbValueMndtryForBldltgYn;

    @Column(name = "APH_SCREENING_REQD_YN")
    private String aphScreeningReqdYn;

    @Column(name = "UNIT_NO_FORMAT_IND")
    private String unitNoFormatInd;

    @Column(name = "VALIDATE_BLD_BAG_LOT_NO_YN")
    private String validateBldBagLotNoYn;

    @Column(name = "INTEGRATION_PROTOCOL_IND")
    private String integrationProtocolInd;

    @Column(name = "BARCODE_LEGEND_FOR_CONFIRM")
    private String barcodeLegendForConfirm;

    @Column(name = "GEN_OTH_UNIT_YN")
    private String genOthUnitYn;

    @Column(name = "BLEEDING_BY_PASS_YN")
    private String bleedingByPassYn;

    @Column(name = "DFLT_BLEEDING_LOC")
    private String dfltBleedingLoc;

    @Column(name = "DFLT_INITIAL_LOC")
    private String dfltInitialLoc;

    @Column(name = "SEARCH_BY_NRIC_YN")
    private String searchByNricYn;

    @Column(name = "DFLT_APH_DEVICE_CODE")
    private String dfltAphDeviceCode;

    @Column(name = "ACCEPT_INI_BLOOD_TYPE_FAIL_YN")
    private String acceptIniBloodTypeFailYn;

    @Column(name = "MIN_AGE_EXCEP_FOR_MALE")
    private Integer minAgeExcepForMale;

    @Column(name = "MAX_AGE_EXCEP_FOR_MALE")
    private Integer maxAgeExcepForMale;

    @Column(name = "MIN_AGE_EXCEP_FOR_FEMALE")
    private Integer minAgeExcepForFemale;

    @Column(name = "MAX_AGE_EXCEP_FOR_FEMALE")
    private Integer maxAgeExcepForFemale;

    @Column(name = "CONSENT_AGE_EXCEP")
    private String consentAgeExcep;

    @Column(name = "CONSENT_AGE_EXCEP_LOC_LANG")
    private String consentAgeExcepLocLang;

    @Column(name = "UNIT_NO_DATA_IND")
    private String unitNoDataInd;

    @Column(name = "UNIT_NO_LENGTH")
    private Integer unitNoLength;

    @Column(name = "UNIT_NO_DATA_TYPE_CHK_YN")
    private String unitNoDataTypeChkYn;

    @Column(name = "DUP_DONATION_CHECK_IND")
    private String dupDonationCheckInd;

    @Column(name = "NOTIFICATION_LETTER_TEXT")
    private String notificationLetterText;

    @Column(name = "NOTIFICATION_LETTER_LOC_LANG")
    private String notificationLetterLocLang;

    @Column(name = "COLL_BEHIND_DAYS_FOR_RESCREEN")
    private Integer collBehindDaysForRescreen;

    @Column(name = "CANCEL_CODE_FOR_RESCREEN")
    private String cancelCodeForRescreen;

    @Column(name = "DFLT_VOLUME_FOR_COMP_YN")
    private String dfltVolumeForCompYn;

    @Column(name = "DONOR_CARD_MSG")
    private String donorCardMsg;

    @Column(name = "BLOOD_BAG_SEG_USED_YN")
    private String bloodBagSegUsedYn;

    @Column(name = "NATIONAL_ID_MANDATORY_YN")
    private String nationalIdMandatoryYn;

    @Column(name = "PRINT_DONOR_CARD_AT_REG_YN")
    private String printDonorCardAtRegYn;

    @Column(name = "ISBT_UNIT_YEAR")
    private Integer isbtUnitYear;

}
