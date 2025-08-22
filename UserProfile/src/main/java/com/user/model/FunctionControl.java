package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Represents the SM_FUNCTION_CONTROL table, storing configuration details for specific functionalities.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_FUNCTION_CONTROL")
public class FunctionControl {
    @Id
    @Column(name = "SITE_ID", nullable = false)
    private String siteId;

    @Column(name = "MODULE_ID")
    private String moduleId;

    @Column(name = "FUNCTIONALITY_ID")
    private String functionalityId;

    @Column(name = "FUNCTIONALITY_DESC")
    private String functionalityDesc;

    @Column(name = "KEY_1")
    private String key1;

    @Column(name = "VALUE_1")
    private String value1;

    @Column(name = "KEY_2")
    private String key2;

    @Column(name = "VALUE_2")
    private String value2;

    @Column(name = "KEY_3")
    private String key3;

    @Column(name = "VALUE_3")
    private String value3;

    @Column(name = "KEY_4")
    private String key4;

    @Column(name = "VALUE_4")
    private String value4;

    @Column(name = "KEY_5")
    private String key5;

    @Column(name = "VALUE_5")
    private String value5;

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
