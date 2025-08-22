package com.registration.model;

import com.registration.model.compositekeys.RlPatientMarkersId;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Entity class representing the RL_PATIENT_MARKERS table.
 */
@Entity
@Data
@Table(name = "RL_PATIENT_MARKERS")
public class RlPatientMarkers {

    @EmbeddedId
    private RlPatientMarkersId id;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "NUMERIC_PREFIX")
    private String numericPrefix;

    @Column(name = "TEST_RESULT")
    private String testResult;

    @Column(name = "RESULT_COMMENT_CODE1")
    private String resultCommentCode1;

    @Column(name = "RESULT_COMMENT_DESC1")
    private String resultCommentDesc1;

    @Column(name = "RESULT_DATE_TIME")
    private LocalDateTime resultDateTime;

    @Column(name = "PREV_DELTA_RESULT")
    private String prevDeltaResult;

    @Column(name = "REQUEST_DATE_TIME")
    private LocalDateTime requestDateTime;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;


}
