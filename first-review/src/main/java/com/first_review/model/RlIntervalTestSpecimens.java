package com.first_review.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_INTERVAL_TEST_SPECIMENS table.
 * <p>
 * This table is used to store interval test specimen details.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_INTERVAL_TEST_SPECIMENS")
public class RlIntervalTestSpecimens {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "INTERVAL_TEST_SPECIMEN_NO")
    private Long intervalTestSpecimenNo;

    @Column(name = "GROUP_TEST_CODE")
    private String groupTestCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "SPECIMEN_COLLECT_DATE_TIME")
    private Date specimenCollectDateTime;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "SEQ_NO")
    private Long seqNo;

    @Column(name = "CANCELLED_YN")
    private String cancelledYn;

    @Column(name = "SPECIMEN_COLLECT_YN")
    private String specimenCollectYn;

    @Column(name = "SPECIMEN_COLLECTED_BY")
    private String specimenCollectedBy;

    @Column(name = "SPECIMEN_DISPATCH_YN")
    private String specimenDispatchYn;

    @Column(name = "SPECIMEN_DISPATCH_DATE_TIME")
    private Date specimenDispatchDateTime;

    @Column(name = "SPECIMEN_DISPATCHED_BY")
    private String specimenDispatchedBy;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "SPECIMEN_DISPATCH_MODE")
    private String specimenDispatchMode;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;
}
