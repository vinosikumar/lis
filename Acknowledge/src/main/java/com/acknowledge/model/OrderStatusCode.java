package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the OR_ORDER_STATUS_CODE table.
 * <p>
 * This table contains valid order status codes matched with orders.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_STATUS_CODE")
public class OrderStatusCode {

    @Id
    @Column(name = "ORDER_STATUS_CODE")
    private String orderStatusCode;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "ORDER_STATUS_TYPE")
    private String orderStatusType;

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
