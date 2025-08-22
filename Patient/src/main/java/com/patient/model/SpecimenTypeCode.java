package com.patient.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Model class representing the RL_SPECIMEN_TYPE_CODE_LANG_VW view.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_SPECIMEN_TYPE_CODE_LANG_VW")
public class SpecimenTypeCode {

    @Id
    @Column(name = "SPECIMEN_TYPE_CODE", length = 4, nullable = false)
    private String specimenTypeCode;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordb;

    @Column(name = "SPECIMEN_DESC", length = 100)
    private String specimenDesc;

    @Column(name = "NO_OF_COLL_LABELS", precision = 2, scale = 0)
    private Integer noOfCollLabels;

    @Column(name = "DESC_ON_LABEL", length = 100)
    private String descOnLabel;

    @Column(name = "DISPOSE_PERIOD", precision = 5, scale = 0)
    private Integer disposePeriod;

    @Column(name = "DISPOSE_PERIOD_UNIT", length = 4)
    private String disposePeriodUnit;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;
}
