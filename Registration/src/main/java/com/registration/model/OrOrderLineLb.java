package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing an order line in the OR_ORDER_LINE_LB table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_LINE_LB")
public class OrOrderLineLb {

    @Id
    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "ORDER_LINE_NUM")
    private Long orderLineNum;

    @Column(name = "SPECIMEN_TYPE")
    private String specimenType;

    @Column(name = "COLL_LABEL_GEN_RULE")
    private String collLabelGenRule;

    @Column(name = "COLL_LABEL_GEN_DATE_TIME")
    private Date collLabelGenDateTime;

    @Column(name = "SPECIMEN_COLLECT_YN")
    private String specimenCollect;

    @Column(name = "SPECIMEN_COLLECT_DATE_TIME")
    private Date specimenCollectDateTime;

    @Column(name = "SPECIMEN_COLLECTED_BY")
    private String specimenCollectedBy;

    @Column(name = "SPECIMEN_REQD_YN")
    private String specimenReqd;

    @Column(name = "COLL_REQD_YN")
    private String collReqd;

    @Column(name = "SPECIMEN_COLLECT_REMARKS")
    private String specimenCollectRemarks;

    @Column(name = "DISPATCH_REQD_YN")
    private String dispatchReqd;

    @Column(name = "SPECIMEN_DISPATCH_YN")
    private String specimenDispatch;

    @Column(name = "SPECIMEN_DISPATCH_DATE_TIME")
    private Date specimenDispatchDateTime;

    @Column(name = "SPECIMEN_DISPATCHED_BY")
    private String specimenDispatchedBy;

    @Column(name = "SPECIMEN_DISPATCH_MODE")
    private String specimenDispatchMode;

    @Column(name = "SPECIMEN_DISPATCH_REMARKS")
    private String specimenDispatchRemarks;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

}

