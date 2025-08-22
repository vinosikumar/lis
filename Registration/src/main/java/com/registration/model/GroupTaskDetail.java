package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_GROUP_TASK_DETAIL")
public class GroupTaskDetail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "GROUP_TASK_CODE", length = 4, nullable = false)
    private String groupTaskCode;
    
    @Column(name = "TASK_CODE", length = 4, nullable = false)
    private String taskCode;
    
    @Column(name = "SECTION_CODE", length = 4, nullable = false)
    private String sectionCode;
    
    @Column(name = "SEQ_NO")
    private Long seqNo;
    
    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;
    
    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;
    
    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

} 