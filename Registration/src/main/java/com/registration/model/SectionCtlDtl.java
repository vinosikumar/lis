package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_SECTION_CTL_DTL table.
 * <p>
 * This table is used to retrieve specimen prefixes and related details.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_SECTION_CTL_DTL")
public class SectionCtlDtl {

    @Id
    @Column(name = "SPECIMEN_PREFIX")
    private Long specimenPrefix;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "SITE_CODE")
    private String siteCode;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "LABEL_GEN_DIRECT_REGN_YN")
    private String labelGenDirectRegn;

    @Column(name = "DEFAULT_SPECIMEN_NO")
    private Long defaultSpecimenNo;

    @Column(name = "NEXT_SPECIMEN_NO")
    private Long nextSpecimenNo;

    @Column(name = "LAST_NUM_DATE_TIME")
    private Date lastNumDateTime;

    @Column(name = "CONTACT_PERSON")
    private String contactPerson;

    @Column(name = "TEL_NUM")
    private String telNum;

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

