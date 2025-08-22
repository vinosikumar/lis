package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_CATEGORY_CODE_LANG_VW")
@RequiredArgsConstructor
public class CategoryCodeLangVw {

    @Id
    @Column(name = "CATEGORY_CODE", length = 4, nullable = false)
    private String categoryCode;

    @Column(name = "LANGUAGE_ID", length = 6, nullable = false)
    private String languageId;

    @Column(name = "ORDBY", precision = 4, scale = 0)
    private Integer ordby;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "NEXT_CATEGORY_NUMBER", precision = 10, scale = 0)
    private Long nextCategoryNumber;

    @Column(name = "DEF_CATEGORY_NUMBER", precision = 10, scale = 0)
    private Long defCategoryNumber;

    @Column(name = "PRINT_SPEC_LABEL_YN", length = 1)
    private String printSpecLabelYn;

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

    @Column(name = "RESET_NUM_INTERVAL", length = 3)
    private String resetNumInterval;

}

