package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RESULT_LOG")
public class RLResultLog {
    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "USERID")
    private String userId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "GROUP_TEST_CODE")
    private String groupTestCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "LOG_DATE_TIME")
    private LocalDateTime logDateTime;

    @Column(name = "STATISTIC_IND")
    private String statisticInd;

    @Column(name = "NUMERIC_PREFIX")
    private String numericPrefix;

    @Column(name = "NUMERIC_RESULT")
    private String numericResult;

    @Column(name = "RESULT_COMMENT_CODE")
    private String resultCommentCode;

    @Column(name = "RESULT_STATUS")
    private String resultStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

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
