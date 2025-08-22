package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the MP_LANGUAGE table.
 */


@Entity
@Table(name = "MP_LANGUAGE")
@Data
public class Language {

    @Id
    @Column(name = "LANG_ID")
    private String langId;

    @Column(name = "LONG_NAME")
    private String longName;

    @Column(name = "SHORT_NAME")
    private String shortName;

    @Column(name = "EFF_STATUS")
    private String effStatus;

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

    @Column(name = "DFLT_LANG_ONLINE_REPORT")
    private String defaultLangOnlineReport;


}

