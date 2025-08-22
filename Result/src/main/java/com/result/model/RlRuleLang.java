package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Table(name = "RL_RULE_LANG_VW")
public class RlRuleLang {

    @Id
    @Column(name = "RULE_CODE", nullable = false, length = 30)
    private String ruleCode;

    @Column(name = "LANGUAGE_ID", nullable = false, length = 6)
    private String languageId;

    @Column(name = "ORDBY", nullable = false)
    private Long orderBy;

    @Column(name = "LONG_DESC", nullable = true, length = 300)
    private String longDesc;

    @Column(name = "SHORT_DESC", nullable = true, length = 300)
    private String shortDesc;

    @Column(name = "SECTION_CODE", nullable = true, length = 3)
    private String sectionCode;

    @Column(name = "TEC_REV_YN", nullable = true, length = 3)
    private String tecRevYn;

    @Column(name = "PATH_REV_TYPE", nullable = true, length = 3)
    private String pathRevType;

    @Column(name = "ORDER_TESTS_YN", nullable = true, length = 3)
    private String orderTestsYn;

    @Column(name = "USER_MARKER_CODE", nullable = true, length = 12)
    private String userMarkerCode;

    @Column(name = "RULE_COMMENT", nullable = true, length = 240)
    private String ruleComment;

    @Column(name = "ADDED_BY_ID", nullable = true, length = 90)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = true)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = true, length = 90)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = true, length = 6)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", nullable = true, length = 90)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = true)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = true, length = 90)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = true, length = 6)
    private String modifiedFacilityId;

    @Column(name = "STATUS", nullable = true, length = 3)
    private String status;

}
