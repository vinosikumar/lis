package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_SAMPLE_TASK_HDR")
public class SampleTaskHdr {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;
    
    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;
    
    @Column(name = "SAMPLE_ID", nullable = false, length = 5)
    private String sampleId;
    
    @Column(name = "BLOCK_SEQ_NO")
    private Integer blockSeqNo;
    
    @Column(name = "GROUP_TASK_CODE", nullable = false, length = 4)
    private String groupTaskCode;
    
    @Column(name = "TASK_COMPLETED_YN", length = 1)
    private String taskCompletedYn;
    
    @Column(name = "GROUP_TASK_SEQ_NO")
    private Integer groupTaskSeqNo;
    
    @Column(name = "ALPHA_GROUP_TASK_SEQ_NO", length = 5)
    private String alphaGroupTaskSeqNo;
    
    @Column(name = "DEFAULT_TASK_YN", length = 1)
    private String defaultTaskYn;
    
    @Column(name = "SLIDE_LEVEL_CODE", length = 4)
    private String slideLevelCode;
    
    @Column(name = "REGROSSING_YN", length = 1)
    private String regrossingYn;
    
    @Column(name = "REGROSS_ID", length = 15)
    private String regrossId;
    
    @Column(name = "TASK_INDICATOR", length = 2)
    private String taskIndicator;
    
    @Column(name = "TRANS_SEQ_NO")
    private Long transSeqNo;
    
    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;
    
    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;
    
    @Column(name = "CANCELLED_BY", length = 30)
    private String cancelledBy;
    
    @Column(name = "CANCEL_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date cancelDateTime;
    
    @Column(name = "SLIDE_FOR_GROUP_TASK_SEQ_NO")
    private Integer slideForGroupTaskSeqNo;
    
    @Column(name = "SLIDE_FOR_TASK_SEQ_NO")
    private Integer slideForTaskSeqNo;
    
    @Column(name = "ANATOMY_SLIDE_NO", length = 5)
    private String anatomySlideNo;
    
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
    
    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;
    
    @Column(name = "CONTROL_SLIDE_PRINTED_YN", length = 1)
    private String controlSlidePrintedYn;
    
    @Column(name = "DELETED_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date deletedDateTime;
    
    @Column(name = "DELETED_YN", length = 1)
    private String deletedYn;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}