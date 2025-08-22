package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the MP_ETHNIC_GROUP_LANG_VW table.
 */

@Entity
@Table(name = "MP_ETHNIC_GROUP_LANG_VW")
@Data
public class MPEthnicGroupLang {

    @Id
    @Column(name = "ETHNIC_GROUP_CODE")
    private String ethnicGroupCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC")
    private String longDescription;

    @Column(name = "SHORT_DESC")
    private String shortDescription;

    @Column(name = "RACE_CODE")
    private String raceCode;

    @Column(name = "EFF_DATE_FROM")
    private Date effectiveDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effectiveDateTo;

    @Column(name = "EFF_STATUS")
    private String effectiveStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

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
