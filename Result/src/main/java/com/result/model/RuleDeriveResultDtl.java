package com.result.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_RULE_DERIVE_RESULT_DTL")
public class RuleDeriveResultDtl {

    @Id
    @Column(name = "DERIVE_CODE", length = 4, nullable = false)
    private String deriveCode;

    @Column(name = "DERIVE_TEST_CODE", length = 10, nullable = false)
    private String deriveTestCode;

    @Column(name = "DERIVE_SEQ_NO", nullable = false)
    private Long deriveSeqNo;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "COMPONENT", length = 3, nullable = false)
    private String component;

    @Column(name = "SEQ_NO", nullable = false)
    private Long seqNo;

    @Column(name = "OPERATOR_1", length = 3, nullable = false)
    private String operator1;

    @Column(name = "VALUE", length = 15, nullable = false)
    private String value;

    @Column(name = "NUMERIC_PREFIX", length = 1)
    private String numericPrefix;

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
}
