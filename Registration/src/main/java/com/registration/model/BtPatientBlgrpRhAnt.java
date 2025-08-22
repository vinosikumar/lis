package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "BT_PATIENT_BLGRP_RH_ANT")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BtPatientBlgrpRhAnt {

    @Id
    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "BLOOD_GROUP", length = 4)
    private String bloodGroup;

    @Column(name = "RHESUS_CODE", length = 4)
    private String rhesusCode;

    @Column(name = "ANTIBODY_CODE1", length = 4)
    private String antibodyCode1;

    @Column(name = "ANTIBODY_CODE2", length = 4)
    private String antibodyCode2;

    @Column(name = "ANTIBODY_CODE3", length = 4)
    private String antibodyCode3;

    @Column(name = "ANTIBODY_CODE4", length = 4)
    private String antibodyCode4;

    @Column(name = "ANTIBODY_CODE5", length = 4)
    private String antibodyCode5;

    @Column(name = "DONOR_ID", length = 20)
    private String donorId;

    @Column(name = "RH_PHENO_TYPE_CODE", length = 4)
    private String rhPhenoTypeCode;

    @Column(name = "PHENO_TYPE_REPORTED_DATE")
    @Temporal(TemporalType.DATE)
    private Date phenoTypeReportedDate;

    @Column(name = "BLOOD_GROUP_REPORTED_DATE")
    @Temporal(TemporalType.DATE)
    private Date bloodGroupReportedDate;

    @Column(name = "RARE_BLOOD_GROUP_YN", length = 1)
    private String rareBloodGroupYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;
}
