package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the RL_RESULT_SNOMED table.
 */
@Entity
@Data
@Table(name = "RL_RESULT_SNOMED")
public class RlResultSnomed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SERIAL_NO", nullable = false)
    private Long serialNo;

    @Column(name = "OPERATING_FACILITY_ID", length = 50)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", precision = 15, scale = 0)
    private String specimenNo;

    @Column(name = "PATIENT_ID", length = 50)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", length = 50)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 50)
    private String testCode;

    @Column(name = "SNOMED_CODE", length = 50)
    private String snomedCode;

    @Column(name = "SNOMED_MARKER_CODE_1", length = 50)
    private String snomedMarkerCode1;

    @Column(name = "USER_MARKER_CODE_1", length = 50)
    private String userMarkerCode1;

    @Column(name = "SNOMED_CODE_2", length = 50)
    private String snomedCode2;

    @Column(name = "SNOMED_MARKER_CODE_2", length = 50)
    private String snomedMarkerCode2;

    @Column(name = "USER_MARKER_CODE_2", length = 50)
    private String userMarkerCode2;

    @Column(name = "MODIFY_LOG_SEQ_NO", precision = 15, scale = 0)
    private Long modifyLogSeqNo;

    @Column(name = "ADDED_BY_ID", length = 50)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 50)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 50)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
