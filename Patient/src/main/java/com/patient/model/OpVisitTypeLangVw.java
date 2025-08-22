package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "OP_VISIT_TYPE_LANG_VW")
public class OpVisitTypeLangVw {

    @Id
    @Column(name = "FACILITY_ID", length = 30)
    private String facilityId;

    @Column(name = "VISIT_TYPE_CODE", length = 30)
    private String visitTypeCode;

    @Column(name = "LANGUAGE_ID", length = 30)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordby;

    @Column(name = "LONG_DESC", length = 100)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 100)
    private String shortDesc;

    @Column(name = "VISIT_TYPE_IND", length = 1)
    private String visitTypeInd;

    @Column(name = "MAX_APPT_DURATION")
    private Integer maxApptDuration;

    @Column(name = "MAX_APPT_SLOTS")
    private Integer maxApptSlots;

    @Column(name = "ORDER_CATALOG_CRITERIA", length = 100)
    private String orderCatalogCriteria;

    @Column(name = "PRE_ADMIT_ORDER_CATALOG_CODE", length = 30)
    private String preAdmitOrderCatalogCode;

    @Column(name = "PRE_ADMIT_DAYS")
    private Integer preAdmitDays;

    @Column(name = "RD_APPL_YN", length = 1)
    private String rdApplYn;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "EFF_STATUS", length = 1)
    private String effStatus;

    @Column(name = "VIRTUAL_CONSULTATION", length = 1)
    private String virtualConsultation;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 30)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 30)
    private String modifiedFacilityId;
}
