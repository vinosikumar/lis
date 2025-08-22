package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_SAMPLE_TASK_DETAILS")
public class SampleTaskDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;

    @Column(name = "SAMPLE_ID", length = 5, nullable = false)
    private String sampleId;

    @Column(name = "GROUP_TASK_CODE", length = 4, nullable = false)
    private String groupTaskCode;

    @Column(name = "TRANS_SEQ_NO")
    private Long transSeqNo;

    @Column(name = "TASK_INDICATOR", length = 2)
    private String taskIndicator;

    @Column(name = "AFFECTED_IND", length = 4)
    private String affectedInd;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;

    @Column(name = "CANCELLED_BY", length = 30)
    private String cancelledBy;

    @Column(name = "CANCEL_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date cancelDateTime;

    @Column(name = "SLIDE_FOR_TRANS_SEQ_NO")
    private Long slideForTransSeqNo;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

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

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
