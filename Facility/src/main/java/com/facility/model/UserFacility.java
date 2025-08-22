package com.facility.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing user-facility access details.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "USER_FACILITY")
public class UserFacility {

    @Id
    @Column(name = "APPL_USER_ID", nullable = false)
    private String applUserId;

    @Column(name = "APPL_USER_NAME", length = 2)
    private String applUserName;

    @Column(name = "FACILITY_ID", length = 35)
    private String facilityId;

    @Column(name = "FACILITY_NAME", length = 35)
    private String facilityName;

    @Column(name = "ACCESS_EFF_DATE_FROM")
    private Date accessEffDateFrom;

    @Column(name = "ACCESS_EFF_DATE_TO")
    private Date accessEffDateTo;

    @Column(name = "REMARKS", length = 200)
    private String remarks;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;
}
