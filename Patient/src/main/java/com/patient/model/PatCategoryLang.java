package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the MP_PAT_CATEGORY_LANG_VW table.
 */

@Entity
@Table(name = "MP_PAT_CATEGORY_LANG_VW")
@Data
public class PatCategoryLang {

    @Id
    @Column(name = "PAT_CAT_CODE")
    private String patCatCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "GOVT_OR_PVT_IND")
    private String govtOrPvtInd;

    @Column(name = "EXP_VAL_APPL_YN")
    private String expValApplYn;

    @Column(name = "EXP_PERIOD_IN_DAYS")
    private Integer expPeriodInDays;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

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

}

