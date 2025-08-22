package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the RL_RESULT_TEXT_CODE table.
 */
@Entity
@Data
@Table(name = "RL_RESULT_TEXT_CODE")
public class RlResultTextCode {

    @Id
    @Column(name = "RESULT_TEXT_CODE", nullable = false, length = 50)
    private String resultTextCode;

    @Column(name = "LONG_DESC", length = 255)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 255)
    private String shortDesc;

    @Column(name = "SECTION_CODE", length = 50)
    private String sectionCode;

    @Column(name = "RESULT_TEXT", length = 4000)
    private String resultText;

    @Column(name = "CANCER_REGISTER_YN", length = 1)
    private String cancerRegisterYn;

    @Column(name = "DIAGNOSIS_YN", length = 1)
    private String diagnosisYn;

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

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "PRINT_DESC_IN_REPORT_YN", length = 1)
    private String printDescInReportYn;

    @Column(name = "PRINT_DESC_IN_BOLD_YN", length = 1)
    private String printDescInBoldYn;

    @Column(name = "PRINT_DESC_UNDERLINED_YN", length = 1)
    private String printDescUnderlinedYn;

}
