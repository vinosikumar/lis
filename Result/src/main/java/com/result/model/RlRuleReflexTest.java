package com.result.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_RULE_REFLEX_TEST")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlRuleReflexTest {

    @Id
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "RULE_CODE", nullable = false, length = 10)
    private String ruleCode;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "SEQ_NO", nullable = false)
    private Integer seqNo;

    @Column(name = "BILL_YN", length = 1)
    private String billYn;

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
}
