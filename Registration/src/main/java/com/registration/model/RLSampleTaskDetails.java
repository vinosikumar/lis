package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "RL_SAMPLE_TASK_DETAILS")
@Data
@NoArgsConstructor
public class RLSampleTaskDetails {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 255)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "SECTION_CODE", length = 50)
    private String sectionCode;

    @Column(name = "SAMPLE_ID", length = 255)
    private String sampleId;

    @Column(name = "GROUP_TASK_CODE", length = 50)
    private String groupTaskCode;

    @Column(name = "TRANS_SEQ_NO")
    private Long transSeqNo;

    @Column(name = "TASK_INDICATOR", length = 1)
    private String taskIndicator;

    @Column(name = "AFFECTED_IND", length = 1)
    private String affectedInd;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "CANCEL_CODE", length = 50)
    private String cancelCode;

    @Column(name = "CANCELLED_BY", length = 255)
    private String cancelledBy;

    @Column(name = "CANCEL_DATE_TIME")
    private LocalDateTime cancelDateTime;

    @Column(name = "SLIDE_FOR_TRANS_SEQ_NO")
    private Long slideForTransSeqNo;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 255)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 255)
    private String modifiedFacilityId;

    @Column(name = "ADDED_BY_ID", length = 255)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 255)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}