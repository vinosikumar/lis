package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Entity class representing the MP_RELIGION_LANG_VW table.
 */

@Entity
@Table(name = "MP_RELIGION_LANG_VW")
@Data
public class MPReligionLang {

    @Id
    @Column(name = "RELGN_CODE")
    private String religionCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC")
    private String longDescription;

    @Column(name = "SHORT_DESC")
    private String shortDescription;

    @Column(name = "EFF_DATE_FROM")
    private LocalDateTime effectiveDateFrom;

    @Column(name = "EFF_DATE_TO")
    private LocalDateTime effectiveDateTo;

    @Column(name = "EFF_STATUS")
    private String effectiveStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWorkstationNumber;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWorkstationNumber;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

}

