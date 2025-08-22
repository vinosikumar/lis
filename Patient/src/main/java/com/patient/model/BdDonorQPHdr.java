package com.patient.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

@Entity
@Table(name = "BD_DONOR_Q_P_HDR")
@Getter
@Setter
public class BdDonorQPHdr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PHYSICAL_DATE")
    @Temporal(TemporalType.DATE)
    private Date physicalDate;

    @Column(name = "DISCONTINUE_YN")
    private String discontinueYn;

    @Column(name = "DISCONTINUE_CODE")
    private String discontinueCode;

    @Column(name = "BLEEDING_START_DATETIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date bleedingStartDatetime;

    @Column(name = "BLEEDING_END_DATETIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date bleedingEndDatetime;

    @Column(name = "BLEEDING_LOCATION")
    private String bleedingLocation;

    @Column(name = "BLEEDING_USER")
    private String bleedingUser;

    @Column(name = "BLEEDING_DATE")
    @Temporal(TemporalType.DATE)
    private Date bleedingDate;

    @Column(name = "BLOOD_TYPING_USER")
    private String bloodTypingUser;

    @Column(name = "BLOOD_TYPING_DATE")
    @Temporal(TemporalType.DATE)
    private Date bloodTypingDate;

    @Column(name = "SCREEN_RESULT_USER")
    private String screenResultUser;

    @Column(name = "SCREEN_RESULT_DATE")
    @Temporal(TemporalType.DATE)
    private Date screenResultDate;

    @Column(name = "DONOR_WEIGHT")
    private Double donorWeight;

    @Column(name = "DONOR_TEMPERATURE")
    private Double donorTemperature;

    @Column(name = "DONOR_PULSE")
    private Double donorPulse;

    @Column(name = "DONOR_HIGH_BP")
    private Double donorHighBp;

    @Column(name = "DONOR_LOW_BP")
    private Double donorLowBp;

    @Column(name = "UNIT_ACCEPTED_YN")
    private String unitAcceptedYn;

    @Column(name = "SCRN_RESULT_OVERRIDE_YN")
    private String scrnResultOverrideYn;

    @Column(name = "CANCELLED_YN")
    private String cancelledYn;

    @Column(name = "CANCEL_CODE")
    private String cancelCode;

    @Column(name = "DONATION_IN_HOUSE_YN")
    private String donationInHouseYn;

    @Column(name = "MOBILE_UNIT_CODE")
    private String mobileUnitCode;

    @Column(name = "MOBILE_DRIVE_DATE")
    @Temporal(TemporalType.DATE)
    private Date mobileDriveDate;

    @Column(name = "DONATION_GROUP_CODE")
    private String donationGroupCode;

    @Column(name = "HB_UNIT")
    private String hbUnit;

    @Column(name = "APH_DEVICE_CODE")
    private String aphDeviceCode;

    @Column(name = "BLOOD_BAG_CODE")
    private String bloodBagCode;

    @Column(name = "BLOOD_COMPONENT_PREPARED_YN")
    private String bloodComponentPreparedYn;

    @Column(name = "BLOOD_COMPONENT_PREPARED_DATE")
    @Temporal(TemporalType.DATE)
    private Date bloodComponentPreparedDate;

    @Column(name = "HB_RANGE")
    private Double hbRange;

    @Column(name = "GROUP_DONATION_YN")
    private String groupDonationYn;

    @Column(name = "PROCEED_TO_BLEEDING")
    private String proceedToBleeding;

    @Column(name = "UNIT_MEASURED_WT")
    private Double unitMeasuredWt;

    @Column(name = "PROCEEDING_REMARKS")
    private String proceedingRemarks;

    @Column(name = "STORAGE_LOC_CODE")
    private String storageLocCode;

    @Column(name = "CANCEL_USER")
    private String cancelUser;

    @Column(name = "CANCEL_DATE")
    @Temporal(TemporalType.DATE)
    private Date cancelDate;

    @Column(name = "BATCH_NO")
    private String batchNo;

    @Column(name = "BATCH_TRANS_DATE")
    @Temporal(TemporalType.DATE)
    private Date batchTransDate;

    @Column(name = "CONSENT_FORM_REV_BY")
    private String consentFormRevBy;

    @Column(name = "CONSENT_FORM_REV_DATE")
    @Temporal(TemporalType.DATE)
    private Date consentFormRevDate;

    @Column(name = "KIT_NO")
    private String kitNo;

    @Column(name = "BLOOD_BAG_LOT_NO")
    private String bloodBagLotNo;

    @Column(name = "SOLUTION_LOT_NO")
    private String solutionLotNo;

    @Column(name = "OPERATOR")
    private String operator;

    @Column(name = "BLEEDING_END_BY")
    private String bleedingEndBy;

    @Column(name = "REACTION_CODE")
    private String reactionCode;

    @Column(name = "BLOOD_BAG_WEIGHT_SEQ_NO")
    private Double bloodBagWeightSeqNo;

    @Column(name = "FATE_CODE")
    private String fateCode;

    @Column(name = "BLOOD_AGITATOR_CODE")
    private String bloodAgitatorCode;

    @Column(name = "FATED_DATE")
    @Temporal(TemporalType.DATE)
    private Date fatedDate;

    @Column(name = "DEFERRED_DATE")
    @Temporal(TemporalType.DATE)
    private Date deferredDate;

    @Column(name = "FATED_BY")
    private String fatedBy;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "QSTNNR_BYPASSED_YN")
    private String qstnnrBypassedYn;

    @Column(name = "BLOOD_GRP_AMENDED_YN")
    private String bloodGrpAmendedYn;

    @Column(name = "PRE_DONATE_OVERIDE_BY_USER_YN")
    private String preDonateOverideByUserYn;

    @Column(name = "SEND_FOR_COMP_PREP_YN")
    private String sendForCompPrepYn;

    @Column(name = "SEND_FOR_COMP_PREP_DATE")
    @Temporal(TemporalType.DATE)
    private Date sendForCompPrepDate;

    @Column(name = "COMP_PREP_EQUIPMENT_CODE")
    private String compPrepEquipmentCode;

    @Column(name = "RLST_RH_GENO_TYPE")
    private String rlstRhGenoType;

    @Column(name = "INCIDENCE_CODE")
    private String incidenceCode;

    @Column(name = "VENEPUNCT_CODE")
    private String venepunctCode;

    @Column(name = "BLEEDING_BY_PASS_YN")
    private String bleedingByPassYn;

    @Column(name = "INITIAL_BLOOD_TYPE_ACTION_IND")
    private String initialBloodTypeActionInd;

    @Column(name = "AGE_EXCEPTION_IND")
    private String ageExceptionInd;

    @Column(name = "AGE_EXCEPTION_CONSENT_BY")
    private String ageExceptionConsentBy;

    @Column(name = "AGE_EXCEPTION_CONSENT_DATE")
    @Temporal(TemporalType.DATE)
    private Date ageExceptionConsentDate;

    @Column(name = "SCREENING_IND")
    private String screeningInd;

    @Column(name = "DONOR_RESCREEN_YN")
    private String donorRescreenYn;

    @Column(name = "RLST_RH_PHENO_TYPE")
    private String rlstRhPhenoType;

    @Column(name = "BLOOD_BAG_SEG_NO")
    private String bloodBagSegNo;
}
