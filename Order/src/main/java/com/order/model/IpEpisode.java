package com.order.model;

import com.order.composite.IpEpisodeId;
import com.order.composite.RlRequestDetailsId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "IP_EPISODE")
public class IpEpisode {

    @EmbeddedId
    private IpEpisodeId id;

    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "PATIENT_ID", length = 60)
    private String patientId;

    @Column(name = "PATIENT_CLASS", length = 6)
    private String patientClass;

    @Column(name = "EPISODE_TYPE", length = 3)
    private String episodeType;

    @Column(name = "ADMISSION_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date admissionDateTime;

    @Column(name = "ADMISSION_TYPE_CODE", length = 12)
    private String admissionTypeCode;

    @Column(name = "ADM_TYPE_IND", length = 3)
    private String admTypeInd;

    @Column(name = "CHIEF_COMPLAINT", length = 180)
    private String chiefComplaint;

    @Column(name = "MED_SPLTY_GRP_CODE", length = 12)
    private String medSpltyGrpCode;

    @Column(name = "PATIENT_TYPE_CODE", length = 12)
    private String patientTypeCode;

    @Column(name = "DISCHARGE_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dischargeDateTime;

    @Column(name = "DISCHARGE_TYPE_CODE", length = 6)
    private String dischargeTypeCode;

    @Column(name = "REFERRAL_ID", length = 42)
    private String referralId;

    @Column(name = "DISP_REFERRAL_ID", length = 42)
    private String dispReferralId;

    @Column(name = "EPISODE_STATUS", length = 3)
    private String episodeStatus;

    @Column(name = "CANCELLATION_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date cancellationDateTime;

    @Column(name = "CUR_WARD_CODE", length = 12)
    private String curWardCode;

    @Column(name = "CUR_ROOM_NUM", length = 30)
    private String curRoomNum;

    @Column(name = "CUR_BED_NUM", length = 24)
    private String curBedNum;

    @Column(name = "CUR_PHYSICIAN_ID", length = 45)
    private String curPhysicianId;

    @Column(name = "ADDED_BY_ID", length = 90)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 90)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "CUR_BED_CLASS_CODE", length = 6)
    private String curBedClassCode;

    @Column(name = "DISCHARGE_MEDICATION_YN", length = 3)
    private String dischargeMedicationYn;

    @Column(name = "SECURITY_LEVEL", length = 3)
    private String securityLevel;

    @Column(name = "PROTECTION_IND", length = 3)
    private String protectionInd;

    @Column(name = "EXPECTED_DISCHARGE_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date expectedDischargeDate;

}
