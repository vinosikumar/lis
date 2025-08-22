package com.order.model;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "OR_ORDER_COMMENT")
public class OrderComment {

    @Id
    @Column(name = "ORDER_ID", nullable = false, length = 15)
    private String orderId;

    @Column(name = "ACTION_SEQ_NUM", precision = 6, scale = 0)
    private Long actionSeqNum;

    @Lob
    @Column(name = "ORDER_COMMENT")
    private String orderComment;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;


}
