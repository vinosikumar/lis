package com.order.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OP_VISIT")
public class OpVisit {

    @Id
    @Column(name = "VISIT_ID", nullable = false)
    private Long visitId;

    @Column(name = "FACILITY_ID", length = 6, nullable = false)
    private String facilityId;

    @Column(name = "ENCOUNTER_ID", nullable = false)
    private Long encounterId;

    @Column(name = "EPISODE_ID", nullable = true)
    private Long episodeId;

    @Column(name = "PATIENT_ID", length = 60, nullable = false)
    private String patientId;

    @Column(name = "PATIENT_CLASS", length = 6, nullable = false)
    private String patientClass;

    @Column(name = "PATIENT_TYPE", length = 0, nullable = true)
    private String patientType;

    @Column(name = "CLINIC_CODE", length = 12, nullable = false)
    private String clinicCode;

    @Column(name = "PHYSICIAN_ID", length = 45, nullable = true)
    private String physicianId;

    @Column(name = "VISIT_REGN_DATE_TIME", nullable = false)
    private Date visitRegnDateTime;

    @Column(name = "VISIT_TYPE_CODE", length = 12, nullable = true)
    private String visitTypeCode;

    @Column(name = "VISIT_ADM_TYPE_IND", length = 3, nullable = true)
    private String visitAdmTypeInd;

    @Column(name = "APPT_YN", length = 3, nullable = true)
    private String apptYn;

    @Column(name = "EPISODE_TYPE", length = 3, nullable = true)
    private String episodeType;

    @Column(name = "SERVICE_TYPE_CODE", length = 12, nullable = true)
    private String serviceTypeCode;

    @Column(name = "REFERRAL_ID", length = 42, nullable = true)
    private String referralId;

    @Column(name = "DISP_FACILITY_ID", length = 6, nullable = true)
    private String dispFacilityId;

    @Column(name = "DISP_REFERRAL_ID", length = 42, nullable = true)
    private String dispReferralId;

    @Column(name = "REF_SOURCE_TYPE", length = 3, nullable = true)
    private String refSourceType;

    @Column(name = "REF_SOURCE_CODE", length = 18, nullable = true)
    private String refSourceCode;

    @Column(name = "REF_PHYS_ID", length = 45, nullable = true)
    private String refPhysId;

    @Column(name = "REVISIT_YN", length = 3, nullable = false)
    private String revisitYn;

    @Column(name = "REVISIT_DATE", nullable = true)
    private Date revisitDate;

    @Column(name = "REFERRED_YN", length = 3, nullable = false)
    private String referredYn;

    @Column(name = "VISIT_STATUS", length = 3, nullable = true)
    private String visitStatus;

    @Column(name = "CANCELLED_YN", length = 3, nullable = true)
    private String cancelledYn;

    @Column(name = "CANCELLED_BY_ID", length = 90, nullable = true)
    private String cancelledById;

    @Column(name = "CANCELLED_REASON", length = 24, nullable = true)
    private String cancelledReason;

    @Column(name = "CREDIT_AUTH_USER_ID", length = 0, nullable = true)
    private String creditAuthUserId;

    @Column(name = "CREDIT_AUTH_REMARKS", length = 0, nullable = true)
    private String creditAuthRemarks;

    @Column(name = "REVISIT_AFTER_DAYS", nullable = true)
    private Integer revisitAfterDays;

    @Column(name = "AE_VISIT_YN", length = 3, nullable = true)
    private String aeVisitYn;

    @Column(name = "ADDED_BY_ID", length = 90, nullable = false)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 90, nullable = false)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "CONS_END_TIME", nullable = true)
    private Date consEndTime;

    @Column(name = "SECURITY_LEVEL", length = 0, nullable = true)
    private String securityLevel;

    @Column(name = "PROTECTION_IND", length = 0, nullable = true)
    private String protectionInd;

}
