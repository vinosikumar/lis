package com.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Table(name = "IP_ADT_TRN_HIS_VW")
public class Visitno {

    @Id
    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "SRL_NO")
    private Integer srlNo;

    @Column(name = "TRN_CODE")
    private String trnCode;

    @Column(name = "TRN_TYPE")
    private String trnType;

    @Column(name = "TRN_DATE_TIME")
    private Date trnDateTime;

    @Column(name = "FR_NURSING_UNIT_CODE")
    private String frNursingUnitCode;

    @Column(name = "FR_ROOM_NO")
    private String frRoomNo;

    @Column(name = "FR_BED_NO")
    private String frBedNo;

    @Column(name = "FR_BED_CLASS_CODE")
    private String frBedClassCode;

    @Column(name = "FR_BED_TYPE_CODE")
    private String frBedTypeCode;

    @Column(name = "FR_PRACTITIONER_ID")
    private String frPractitionerId;

    @Column(name = "FR_SPECIALTY_CODE")
    private String frSpecialtyCode;

    @Column(name = "ORIG_DEPT_CODE")
    private String origDeptCode;

    @Column(name = "EMERGENCY_TRN_YN")
    private String emergencyTrnYn;

    @Column(name = "PRACTITIONER_TFR_YN")
    private String practitionerTfrYn;

    @Column(name = "TO_NURSING_UNIT")
    private String toNursingUnit;

    @Column(name = "TO_ROOM_NO")
    private String toRoomNo;

    @Column(name = "TO_BED_NO")
    private String toBedNo;

    @Column(name = "TO_BED_CLASS_CODE")
    private String toBedClassCode;

    @Column(name = "TO_BED_TYPE_CODE")
    private String toBedTypeCode;

    @Column(name = "TO_PRACTITIONER_ID")
    private String toPractitionerId;

    @Column(name = "TO_SPECIALTY_CODE")
    private String toSpecialtyCode;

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

    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "TRN_SRL_NUM")
    private Integer trnSrlNum;

    @Column(name = "PHYSICIAN_TFR_YN")
    private String physicianTfrYn;

    @Column(name = "TO_WARD_CODE")
    private String toWardCode;

    @Column(name = "TO_PHYSICIAN_ID")
    private String toPhysicianId;

    @Column(name = "TO_BED_NUM")
    private String toBedNum;

    @Column(name = "TO_ROOM_NUM")
    private String toRoomNum;

    @Column(name = "ADMISSION_TYPE_CODE")
    private String admissionTypeCode;

    @Column(name = "ADT_TRN_STATUS")
    private String adtTrnStatus;

    @Column(name = "CANCELLATION_DATE_TIME")
    private Date cancellationDateTime;

    @Column(name = "CANCELLATION_REASON")
    private String cancellationReason;

    @Column(name = "CANCELLED_BY")
    private String cancelledBy;

    @Column(name = "CHIEF_COMPLAINT")
    private String chiefComplaint;

    @Column(name = "EMERGENCY_TFR_YN")
    private String emergencyTfrYn;

    @Column(name = "FR_BED_NUM")
    private String frBedNum;

    @Column(name = "FR_PHYSICIAN_ID")
    private String frPhysicianId;

    @Column(name = "FR_ROOM_NUM")
    private String frRoomNum;

    @Column(name = "FR_WARD_CODE")
    private String frWardCode;

    @Column(name = "MED_SPLTY_GRP_CODE")
    private String medSpltyGrpCode;

    @Column(name = "PATIENT_TYPE_CODE")
    private String patientTypeCode;

    @Column(name = "EXPECTED_DISCHARGE_DATE")
    private Date expectedDischargeDate;

    @Column(name = "OT_DATE_TIME")
    private Date otDateTime;

    @Column(name = "BED_ALLOCATION_DATE_TIME")
    private Date bedAllocationDateTime;

    @Column(name = "FROM_PRACT_TEAM_ID")
    private String fromPractTeamId;

    @Column(name = "TO_PRACT_TEAM_ID")
    private String toPractTeamId;

    @Column(name = "ADM_DISCHARGE_REFERENCE")
    private String admDischargeReference;

    @Column(name = "FR_SERVICE_CODE")
    private String frServiceCode;

    @Column(name = "TO_SERVICE_CODE")
    private String toServiceCode;

    @Column(name = "BILL_TYPE_CODE")
    private String billTypeCode;

    @Column(name = "BLNG_CLASS_CODE")
    private String blngClassCode;

    @Column(name = "BLNG_SERV_CODE")
    private String blngServCode;

    @Column(name = "SURGERY_REQD_YN")
    private String surgeryReqdYn;

    @Column(name = "TRANSFER_CHARGEABLE_YN")
    private String transferChargeableYn;

    @Column(name = "TRN_CHARGE")
    private Double trnCharge;

    @Column(name = "TRN_CHARGE_DOC_NUM", length = 8)
    private String trnChargeDocNum;

    @Column(name = "TRN_CHARGE_ADJ_AMT")
    private Double trnChargeAdjAmt;

    @Column(name = "TRN_DEP")
    private Double trnDep;

    @Column(name = "TRN_DEP_DOC_NUM", length = 8)
    private String trnDepDocNum;

    @Column(name = "TRN_DEP_ADJ_AMT")
    private Double trnDepAdjAmt;

    @Column(name = "REV_CHARGE")
    private Double revCharge;

    @Column(name = "REV_CHARGE_YN")
    private String revChargeYn;

    @Column(name = "PHYS_FEES_YN")
    private String physFeesYn;

    @Column(name = "FR_DAILY_RATE")
    private Double frDailyRate;

    @Column(name = "TO_DAILY_RATE")
    private Double toDailyRate;

    @Column(name = "RESERVED_YN")
    private String reservedYn;

}
