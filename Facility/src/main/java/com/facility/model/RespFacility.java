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
 * Represents the RespFacility table, storing information about responsibilities and associated facilities.
 * <p>
 * This entity class maps the columns in the RespFacility table, which includes responsibility and facility details.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RESP_FACILITY")
public class RespFacility {

    @Id
    @Column(name = "RESP_ID", nullable = false)
    private String respId;

    @Column(name = "RESP_NAME")
    private String respName;

    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "FACILITY_NAME")
    private String facilityName;

    @Column(name = "REMARKS")
    private String remarks;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "CURR_DB")
    private String currDb;
}
