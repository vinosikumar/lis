package com.registration.model;

import com.registration.model.compositekeys.RlResultTextCodeId;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_RESULT_TEXT_CODE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlResultTextCode {

    @EmbeddedId
    private RlResultTextCodeId id;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "RESULT_TEXT", length = 2000)
    private String resultText;

    @Column(name = "CANCER_REGISTER_YN", length = 1)
    private String cancerRegisterYn;

    @Column(name = "DIAGNOSIS_YN", length = 1)
    private String diagnosisYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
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
