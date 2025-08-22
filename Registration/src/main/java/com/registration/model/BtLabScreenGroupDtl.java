package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "BT_LAB_SCREEN_GROUP_DTL")
@Data
public class BtLabScreenGroupDtl {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bt_lab_screen_group_dtl_seq")
    @SequenceGenerator(name = "bt_lab_screen_group_dtl_seq", sequenceName = "ISEQ$$_89581", allocationSize = 1)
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
    
    @Column(name = "GROUP_TEST_CODE", length = 10)
    private String groupTestCode;
    
    @Column(name = "GROUP_TEST_YN", length = 1)
    private String groupTestYn;
    
    @Column(name = "STATUS", length = 2)
    private String status;
    
    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;
    
    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;
    
    @Column(name = "ADDED_BY_ID", nullable = false, length = 30)
    private String addedById;
    
    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;
    
    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_DATE", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date addedDate;
    
    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 30)
    private String modifiedById;
    
    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_DATE", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;
    
    @Column(name = "PERFORMING_FACILITY_ID", length = 2)
    private String performingFacilityId;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
} 