package com.result.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Data
@Entity
@Table(name = "RL_TEST_RULE")
public class RlTestRule {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "RULE_CODE", length = 10, nullable = false)
    private String ruleCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "SEQ_NO", nullable = false)
    private Long seqNo;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = true)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = true)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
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
