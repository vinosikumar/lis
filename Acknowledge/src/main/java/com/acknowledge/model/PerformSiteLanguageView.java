package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "RL_SITES_LANG_VW")
@Data
public class PerformSiteLanguageView {

    @Id
    @Column(name = "FACILITY_ID", length = 2)
    private String facilityId;

    @Column(name = "SITE_CODE", length = 4)
    private String siteCode;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC", length = 100)
    private String longDescription;

    @Column(name = "SHORT_DESC", length = 100)
    private String shortDescription;

    @Column(name = "INT_OR_EXT", length = 1)
    private String internalOrExternal;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;
}
