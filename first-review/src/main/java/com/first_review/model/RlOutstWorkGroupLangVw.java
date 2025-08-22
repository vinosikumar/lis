package com.first_review.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_OUTST_WORK_GROUP_LANG_VW table.
 * <p>
 * This table is used to manage group code related to language and facility.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_OUTST_WORK_GROUP_LANG_VW")
public class RlOutstWorkGroupLangVw {
    @Id
    @Column(name = "OUTST_WORK_GROUP_CODE")
    private String outstWorkGroupCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "STATISTICS_YN")
    private String statisticsYn;

    @Column(name = "CYTO_STATISTICS_YN")
    private String cytoStatisticsYn;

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
}
