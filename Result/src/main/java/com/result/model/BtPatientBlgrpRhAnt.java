package com.result.model;


import java.time.LocalDateTime;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "BT_PATIENT_BLGRP_RH_ANT")
public class BtPatientBlgrpRhAnt {
    
    @Id
    @Column(name = "PATIENT_ID", nullable = false)
    private String patientId;
    
    @Column(name = "BLOOD_GROUP")
    private String bloodGroup;
    
    @Column(name = "RHESUS_CODE")
    private String rhesusCode;
    
    @Column(name = "ANTIBODY_CODE1")
    private String antibodyCode1;
    
    @Column(name = "ANTIBODY_CODE2")
    private String antibodyCode2;
    
    @Column(name = "ANTIBODY_CODE3")
    private String antibodyCode3;
    
    @Column(name = "ANTIBODY_CODE4")
    private String antibodyCode4;
    
    @Column(name = "ANTIBODY_CODE5")
    private String antibodyCode5;
    
    @Column(name = "DONOR_ID")
    private String donorId;
    
    @Column(name = "RH_PHENO_TYPE_CODE")
    private String rhPhenoTypeCode;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "BLOOD_GROUP_REPORTED_DATE")
    private Date bloodGroupReportedDate;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PHENO_TYPE_REPORTED_DATE")
    private LocalDateTime phenoTypeReportedDate;
    
    @Column(name = "RARE_BLOOD_GROUP_YN")
    private String rareBloodGroupYn;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;
    
    @Column(name = "ADDED_BY_ID")
    private String addedById;
    
    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;
    
    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;
    
    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;
}