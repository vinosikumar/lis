package com.registration.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import lombok.Data;

@Entity
@Table(name = "bd_lab_screen_group_dtl")
@Data
public class BdLabScreenGroupDtl {
    @Id
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;
    
    @Column(name = "UNIT_NO", nullable = false, length = 20)
    private String unitNo;
    
    @Column(name = "PRODUCT_CODE", nullable = false, length = 10)
    private String productCode;
    
    @Column(name = "SPECIMEN_NO", precision = 20)
    private Long specimenNo;
    
    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;
    
    @Column(name = "SCREEN_TEST_CODE", nullable = false, length = 10)
    private String screenTestCode;
    
    @Column(name = "SCREEN_TEST_TYPE", length = 1)
    private String screenTestType;
    
    @Column(name = "GROUP_TEST_YN", length = 1)
    private String groupTestYn;
    
    @Column(name = "SAMPLE_TYPE", length = 2)
    private String sampleType;
    
    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;
    
    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;
    
    @Column(name = "STATUS", length = 2)
    private String status;
    
    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;
    
    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;
    
    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;
    
    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;
    
    @Column(name = "CANCEL_REASON", length = 100)
    private String cancelReason;
    
    @Column(name = "SAMPLE_TYPE_STAGE", length = 2)
    private String sampleTypeStage;
    
    @Column(name = "MISCELLANEOUS_TEST_YN", length = 1)
    private String miscellaneousTestYn;
    
    @Column(name = "PERFORMING_FACILITY_ID", length = 2)
    private String performingFacilityId;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
    
    @Column(name = "TEST_CODE", length = 10)
    private String testCode;
} 