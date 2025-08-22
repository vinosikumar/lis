package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_RULE_DERIVE_RESULT")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlRuleDeriveResult {

    @Id
    @Column(name = "DERIVE_CODE", length = 4, nullable = false)
    private String deriveCode;

    @Column(name = "LONG_DESC", length = 40, nullable = false)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15, nullable = false)
    private String shortDesc;

    @Column(name = "DERIVE_TEST_CODE", length = 10, nullable = false)
    private String deriveTestCode;

    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = false)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1, nullable = false)
    private String status;

}
