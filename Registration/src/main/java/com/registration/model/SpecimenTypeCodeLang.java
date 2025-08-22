package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

/**
 * Entity class for RL_SPECIMEN_TYPE_CODE_LANG_VW.
 */
@Entity
@Table(name = "RL_SPECIMEN_TYPE_CODE_LANG_VW")
public class SpecimenTypeCodeLang {

    @Id
    @Column(name = "SPECIMEN_TYPE_CODE", nullable = false)
    private String specimenTypeCode;

    @Column(name = "LANGUAGE_ID", nullable = false)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "SPECIMEN_DESC")
    private String specimenDesc;

    @Column(name = "NO_OF_COLL_LABELS")
    private Integer noOfCollLabels;

    @Column(name = "DESC_ON_LABEL")
    private String descOnLabel;

    @Column(name = "DISPOSE_PERIOD")
    private Integer disposePeriod;

    @Column(name = "DISPOSE_PERIOD_UNIT")
    private String disposePeriodUnit;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    // Getters and setters
    // Add constructors, equals, hashCode, toString if needed
}

