package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "IP_EPISODE")
public class IpEpisode {
    @Id
    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "PATIENT_CLASS")
    private String patientClass;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "EPISODE_TYPE")
    private String episodeType;

    @Column(name = "ADMISSION_DATE_TIME")
    private LocalDateTime admissionDateTime;

    @Column(name = "ADMISSION_TYPE_CODE")
    private String admissionTypeCode;

    @Column(name = "ADM_TYPE_IND")
    private String admTypeInd;

    @Column(name = "CHIEF_COMPLAINT")
    private String chiefComplaint;

    @Column(name = "MED_SPLTY_GRP_CODE")
    private String medSpltyGrpCode;

    @Column(name = "PATIENT_TYPE_CODE")
    private String patientTypeCode;

    @Column(name = "DISCHARGE_DATE_TIME")
    private LocalDateTime dischargeDateTime;

    @Column(name = "DISCHARGE_TYPE_CODE")
    private String dischargeTypeCode;

    @Column(name = "REFERRAL_ID")
    private String referralId;

    @Column(name = "DISP_REFERRAL_ID")
    private String dispReferralId;

    @Column(name = "EPISODE_STATUS")
    private String episodeStatus;

    @Column(name = "CANCELLATION_DATE_TIME")
    private LocalDateTime cancellationDateTime;

    @Column(name = "CUR_WARD_CODE")
    private String curWardCode;

    @Column(name = "CUR_ROOM_NUM")
    private String curRoomNum;

    @Column(name = "CUR_BED_NUM")
    private String curBedNum;

    @Column(name = "CUR_PHYSICIAN_ID")
    private String curPhysicianId;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "CUR_BED_CLASS_CODE")
    private String curBedClassCode;

    @Column(name = "DISCHARGE_MEDICATION_YN")
    private Character dischargeMedicationYn;

    @Column(name = "SECURITY_LEVEL")
    private String securityLevel;

    @Column(name = "PROTECTION_IND")
    private String protectionInd;

    @Column(name = "EXPECTED_DISCHARGE_DATE")
    private LocalDateTime expectedDischargeDate;
}