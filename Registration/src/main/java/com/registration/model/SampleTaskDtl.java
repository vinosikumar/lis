package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_SAMPLE_TASK_DTL")
public class SampleTaskDtl {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;
    
    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;
    
    @Column(name = "SAMPLE_ID", length = 5, nullable = false)
    private String sampleId;
    
    @Column(name = "BLOCK_SEQ_NO")
    private Integer blockSeqNo;
    
    @Column(name = "GROUP_TASK_CODE", length = 4, nullable = false)
    private String groupTaskCode;
    
    @Column(name = "TASK_CODE", length = 4, nullable = false)
    private String taskCode;
    
    @Column(name = "GROUP_TASK_SEQ_NO")
    private Long groupTaskSeqNo;
    
    @Column(name = "TASK_SEQ_NO")
    private Long taskSeqNo;
    
    @Column(name = "ALPHA_SLIDE_SEQ_NO", length = 5)
    private String alphaSlideSeqNo;
    
    @Column(name = "SLIDE_SEQ_NO")
    private Integer slideSeqNo;
    
    @Column(name = "REGROSSING_YN", length = 1)
    private String regrossingYn;
    
    @Column(name = "TASK_ORDERED_BY", length = 30)
    private String taskOrderedBy;
    
    @Column(name = "TASK_ORDERED_AT")
    @Temporal(TemporalType.TIMESTAMP)
    private Date taskOrderedAt;
    
    @Column(name = "TASK_COMPLETED_YN", length = 1)
    private String taskCompletedYn;
    
    @Column(name = "TASK_COMPLETED_BY", length = 30)
    private String taskCompletedBy;
    
    @Column(name = "TASK_COMPLETED_AT")
    @Temporal(TemporalType.TIMESTAMP)
    private Date taskCompletedAt;
    
    @Column(name = "TASK_SEND_TO", length = 30)
    private String taskSendTo;
    
    @Column(name = "TASK_SEND_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date taskSendDate;
    
    @Column(name = "REGROSS_ID", length = 15)
    private String regrossId;
    
    @Column(name = "SLIDE_LEVEL_CODE", length = 4)
    private String slideLevelCode;
    
    @Column(name = "TASK_INDICATOR", length = 2)
    private String taskIndicator;
    
    @Column(name = "TASK_COMMENT_CODE", length = 4)
    private String taskCommentCode;
    
    @Column(name = "TASK_COMMENT_DESC", length = 500)
    private String taskCommentDesc;
    
    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;
    
    @Column(name = "SLIDE_FOR_GROUP_TASK_SEQ_NO")
    private Integer slideForGroupTaskSeqNo;
    
    @Column(name = "SLIDE_FOR_TASK_SEQ_NO")
    private Integer slideForTaskSeqNo;
    
    @Column(name = "TASK_STARTED_BY", length = 30)
    private String taskStartedBy;
    
    @Column(name = "TASK_START_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date taskStartDateTime;
    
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
    
    @Column(name = "DELETED_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date deletedDateTime;
    
    @Column(name = "DELETED_YN", length = 1)
    private String deletedYn;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;

   
} 