package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_TASK_MAST")
public class TaskMast {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;
    
    @Column(name = "TASK_CODE", length = 4, nullable = false)
    private String taskCode;
    
    @Column(name = "LONG_DESC", length = 40, nullable = false)
    private String longDesc;
    
    @Column(name = "SHORT_DESC", length = 15, nullable = false)
    private String shortDesc;
    
    @Column(name = "WORK_UNITS")
    private Integer workUnits;
    
    @Column(name = "SLIDE_YN", length = 1)
    private String slideYn;
    
    @Column(name = "SPECIAL_STAIN_YN", length = 1)
    private String specialStainYn;
    
    @Column(name = "GROUP_TASK_YN", length = 1)
    private String groupTaskYn;
    
    @Column(name = "SPECIAL_STAIN_TYPE_IND", length = 4)
    private String specialStainTypeInd;
    
    @Column(name = "PRINT_CONTROL_SLIDES_YN", length = 1)
    private String printControlSlidesYn;
    
    @Column(name = "SLIDE_RULE_COUNT")
    private Integer slideRuleCount;
    
    @Column(name = "TASK_IND", length = 4)
    private String taskInd;
    
    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;
    
    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;
    
    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;
    
    @Column(name = "STATUS", length = 1)
    private String status;
    
    @Column(name = "SLIDE_LEVEL_CODE", length = 4)
    private String slideLevelCode;

  
} 