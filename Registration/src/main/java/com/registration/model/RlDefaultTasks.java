package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_DEFAULT_TASKS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlDefaultTasks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "TASK_CODE", length = 4, nullable = false)
    private String taskCode;

    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;

    @Column(name = "SEQ_NO", nullable = false)
    private Long seqNo;

    @Column(name = "TASK_INDICATOR", length = 2)
    private String taskIndicator;

    @Column(name = "ANATOMY_SITE_CODE", length = 4)
    private String anatomySiteCode;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "SLIDE_LEVEL_CODE", length = 4)
    private String slideLevelCode;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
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
}
