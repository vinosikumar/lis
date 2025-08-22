package com.registration.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;

@Data
@Entity
@Table(name = "RL_SPECIMENS_FOR_VERIFY")
public class SpecimensForVerify {

	@Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;
    
    @Column(name = "SPECIMEN_NO", precision = 20)
    private Long specimenNo;
    
    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;
    
    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;
    
    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}

