package com.order.model;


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
@Table(name = "IP_OPEN_EPISODE")
public class IpOpenEpisode {

    @Id
    @Column(name = "FACILITY_ID", nullable = false, length = 2)
    private String facilityId;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "PATIENT_CLASS", nullable = false, length = 2)
    private String patientClass;

    @Column(name = "ENCOUNTER_ID", nullable = false)
    private Long encounterId;

    @Column(name = "EPISODE_TYPE", nullable = false, length = 1)
    private String episodeType;

    @Column(name = "OPEN_EPISODE_ID", nullable = false)
    private Long openEpisodeId;

    @Column(name = "ADMISSION_DATE_TIME", nullable = true)
    private Date admissionDateTime;

    @Column(name = "ADMISSION_TYPE_CODE", nullable = false, length = 2)
    private String admissionTypeCode;

    @Column(name = "ADM_TYPE_IND", nullable = false, length = 1)
    private String admTypeInd;

    @Column(name = "CHIEF_COMPLAINT", nullable = false, length = 8)
    private String chiefComplaint;

    @Column(name = "MED_SPLTY_GRP_CODE", nullable = false, length = 4)
    private String medSpltyGrpCode;

    @Column(name = "REFERRAL_ID", nullable = false, length = 14)
    private String referralId;

    @Column(name = "EPISODE_STATUS", nullable = false, length = 1)
    private String episodeStatus;

    @Column(name = "CANCELLATION_DATE_TIME", nullable = false)
    private Date cancellationDateTime;

    @Column(name = "CUR_WARD_CODE", nullable = false, length = 4)
    private String curWardCode;

    @Column(name = "CUR_ROOM_NUM", nullable = false, length = 10)
    private String curRoomNum;

    @Column(name = "CUR_BED_NUM", nullable = false, length = 8)
    private String curBedNum;

    @Column(name = "CUR_PHYSICIAN_ID", nullable = false, length = 15)
    private String curPhysicianId;

    @Column(name = "ADDED_BY_ID", nullable = true, length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = true)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", nullable = true, length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = true)
    private Date modifiedDate;

    @Column(name = "CUR_BED_CLASS_CODE", nullable = false, length = 2)
    private String curBedClassCode;

    @Column(name = "CUR_BED_TYPE_CODE", nullable = false, length = 2)
    private String curBedTypeCode;

    @Column(name = "EXPECTED_DISCHARGE_DATE", nullable = false)
    private Date expectedDischargeDate;

}
