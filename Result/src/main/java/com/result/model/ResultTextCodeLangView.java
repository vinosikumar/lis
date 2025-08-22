package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_RESULT_TEXT_CODE_LANG_VW")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultTextCodeLangView {

    @Id
    @Column(name = "RESULT_TEXT_CODE", length = 15, nullable = false)
    private String resultTextCode;

    @Column(name = "LANGUAGE_ID", length = 6, nullable = false)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordBy;

    @Column(name = "LONG_DESC", length = 300)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 300)
    private String shortDesc;

    @Column(name = "SECTION_CODE", length = 3)
    private String sectionCode;

    @Column(name = "RESULT_TEXT", length = 4000)
    private String resultText;

    @Column(name = "CANCER_REGISTER_YN", length = 3)
    private String cancerRegisterYn;

    @Column(name = "DIAGNOSIS_YN", length = 3)
    private String diagnosisYn;

    @Column(name = "ADDED_BY_ID", length = 90)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 90)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 6)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 90)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 90)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 6)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 3)
    private String status;

}