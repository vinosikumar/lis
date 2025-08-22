package com.acknowledge.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "RL_PATIENT_MARKERS", schema = "IBAEHIS",
       uniqueConstraints = {
           @UniqueConstraint(name = "RL_PATIENT_MARKERS_UK1", columnNames = {"ID"}),
           @UniqueConstraint(name = "RL_PATIENT_MARKERS_I1", columnNames = {"PATIENT_ID", "TEST_CODE", "RESULT_TYPE_IND"})
       })
public class RlPatientMarkers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", precision = 20, scale = 0)
    private Long specimenNo;

    @Column(name = "NUMERIC_PREFIX", length = 1)
    private String numericPrefix;

    @Column(name = "TEST_RESULT", length = 15)
    private String testResult;

    @Column(name = "RESULT_COMMENT_CODE1", length = 4)
    private String resultCommentCode1;

    @Column(name = "RESULT_COMMENT_DESC1", length = 40)
    private String resultCommentDesc1;

    @Column(name = "RESULT_TYPE_IND", length = 5)
    private String resultTypeInd;

    @Column(name = "RESULT_DATE_TIME")
    private LocalDateTime resultDateTime;

    @Column(name = "PREV_DELTA_RESULT", length = 15)
    private String prevDeltaResult;

    @Column(name = "REQUEST_DATE_TIME")
    private LocalDateTime requestDateTime;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
