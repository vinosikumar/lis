package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_RESULT_TEXT")
public class RlResultText {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", length = 10)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "RESULT_TEXT_CODE", length = 5)
    private String resultTextCode;

    @Column(name = "RESULT_TEXT", length = 2000)
    private String resultText;

    @Column(name = "HIDE_TEXT_YN", length = 1)
    private String hideTextYn;

    @Column(name = "USER_MARKER_CODE", length = 4)
    private String userMarkerCode;

    @Column(name = "CANCER_REGISTER_YN", length = 1)
    private String cancerRegisterYn;

    @Column(name = "DIAGNOSIS_YN", length = 1)
    private String diagnosisYn;

    @Column(name = "SERIAL_NO")
    private Long serialNo;

    @Column(name = "MODIFY_LOG_SEQ_NO")
    private Long modifyLogSeqNo;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "PRINT_DESC_IN_REPORT_YN", length = 1)
    private String printDescInReportYn;

    @Column(name = "PRINT_DESC_IN_BOLD_YN", length = 1)
    private String printDescInBoldYn;

    @Column(name = "PRINT_DESC_UNDERLINED_YN", length = 1)
    private String printDescUnderlinedYn;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}