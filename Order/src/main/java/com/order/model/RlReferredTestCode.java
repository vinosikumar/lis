package com.order.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@Table(name = "RL_REFERRED_TEST_CODE")
public class RlReferredTestCode {

    @Id
    @Column(name = "TEST_CODE", nullable = false, length = 50)
    private String testCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 50)
    private String operatingFacilityId;

    @Column(name = "REFERRED_LAB_CODE", length = 50)
    private String referredLabCode;

    @Column(name = "LEAD_TIME")
    private Integer leadTime;

    @Column(name = "REMARKS1", length = 255)
    private String remarks1;

    @Column(name = "REMARKS2", length = 255)
    private String remarks2;

    @Column(name = "REMARKS3", length = 255)
    private String remarks3;

    @Column(name = "REMARKS4", length = 255)
    private String remarks4;

    @Column(name = "UNITS", length = 50)
    private String units;

    @Column(name = "TEST_CHARGE")
    private BigDecimal testCharge;

    @Column(name = "LOCAL_CURR_CODE", length = 50)
    private String localCurrCode;

    @Column(name = "LOCAL_CURR_RATE")
    private BigDecimal localCurrRate;

    @Column(name = "FOREIGN_CURR_CODE", length = 50)
    private String foreignCurrCode;

    @Column(name = "FOREIGN_CURR_RATE")
    private BigDecimal foreignCurrRate;

    @Column(name = "ADDED_BY_ID", length = 50)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 50)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 50)
    private String modifiedFacilityId;

}

