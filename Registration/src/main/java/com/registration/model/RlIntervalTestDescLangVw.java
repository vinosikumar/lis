package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
@Table(name = "RL_INTERVAL_TEST_DESC_LANG_VW")
public class RlIntervalTestDescLangVw {

    @Id
    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "SEQ_NO")
    private int seqNo;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private String orderBy;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "DURATION_FOR_NEXT_SPECS")
    private Long durationForNextSpecs;

    @Column(name = "DURATION_UNIT")
    private String durationUnit;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_DATE")
    private LocalDate addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_DATE")
    private LocalDate modifiedDate;

    @Column(name = "STATUS")
    private String status;
}
