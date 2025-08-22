package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_INTERVAL_TEST_SPECIMENS")
public class RlIntervalTestSpecimen {

    @Id
    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "INTERVAL_TEST_SPECIMEN_NO")
    private Long intervalTestSpecimenNo;

    @Column(name = "GROUP_TEST_CODE", length = 10)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "SPECIMEN_COLLECT_DATE_TIME")
    private LocalDateTime specimenCollectDateTime;

    @Column(name = "ORDER_TYPE_CODE", length = 4)
    private String orderTypeCode;

    @Column(name = "ORDER_ID", length = 15)
    private String orderId;

    @Column(name = "SEQ_NO")
    private Long seqNo;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "SPECIMEN_COLLECT_YN", length = 1)
    private String specimenCollectYn;

    @Column(name = "SPECIMEN_COLLECTED_BY", length = 30)
    private String specimenCollectedBy;

    @Column(name = "SPECIMEN_DISPATCH_YN", length = 1)
    private String specimenDispatchYn;

    @Column(name = "SPECIMEN_DISPATCH_DATE_TIME")
    private LocalDateTime specimenDispatchDateTime;

    @Column(name = "SPECIMEN_DISPATCHED_BY", length = 30)
    private String specimenDispatchedBy;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "SPECIMEN_DISPATCH_MODE", length = 10)
    private String specimenDispatchMode;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}

