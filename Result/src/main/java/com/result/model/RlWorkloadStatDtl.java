package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_WORKLOAD_STAT_DTL")
public class RlWorkloadStatDtl {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "TRANS_DATE")
    private LocalDateTime transDate;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "WORK_UNIT_ADD_FACTOR")
    private Long workUnitAddFactor;

    @Column(name = "SOURCE_CODE")
    private String sourceCode;

    @Column(name = "SOURCE_TYPE")
    private String sourceType;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;
}