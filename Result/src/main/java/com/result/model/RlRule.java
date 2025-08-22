package com.result.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_RULE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlRule {

    @Id
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "RULE_CODE", nullable = false, length = 10)
    private String ruleCode;

    @Column(name = "LONG_DESC", nullable = false, length = 30)
    private String longDesc;

    @Column(name = "SHORT_DESC", nullable = false, length = 15)
    private String shortDesc;

    @Column(name = "SECTION_CODE", length = 1)
    private String sectionCode;

    @Column(name = "TEC_REV_YN", length = 1)
    private String tecRevYn;

    @Column(name = "PATH_REV_TYPE", length = 1)
    private String pathRevType;

    @Column(name = "ORDER_TESTS_YN", length = 1)
    private String orderTestsYn;

    @Column(name = "USER_MARKER_CODE", length = 4)
    private String userMarkerCode;

    @Column(name = "RULE_COMMENT", length = 80)
    private String ruleComment;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "ANAL_AUTO_RELEASE_YN", length = 1)
    private String analAutoReleaseYn;
}
