package com.result.model;


import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

import com.result.model.compositekeys.SmFunctionControlId;

/**
 * Entity class representing the SM_FUNCTION_CONTROL table.
 */
@Entity
@Table(name = "SM_FUNCTION_CONTROL")
@Data
public class SmFunctionControl {
    
    @EmbeddedId
    private SmFunctionControlId id;

    @Column(name = "FUNCTIONALITY_DESC", length = 255)
    private String functionalityDesc;

    @Column(name = "KEY_1", length = 255)
    private String key1;

    @Column(name = "VALUE_1", length = 255)
    private String value1;

    @Column(name = "KEY_2", length = 255)
    private String key2;

    @Column(name = "VALUE_2", length = 255)
    private String value2;

    @Column(name = "KEY_3", length = 255)
    private String key3;

    @Column(name = "VALUE_3", length = 255)
    private String value3;

    @Column(name = "KEY_4", length = 255)
    private String key4;

    @Column(name = "VALUE_4", length = 255)
    private String value4;

    @Column(name = "KEY_5", length = 255)
    private String key5;

    @Column(name = "VALUE_5", length = 255)
    private String value5;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_BY_ID", length = 255)
    private String addedById;

    @Column(name = "ADDED_AT_WS_NO", length = 255)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 255)
    private String addedFacilityId;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_BY_ID", length = 255)
    private String modifiedById;

    @Column(name = "MODIFIED_AT_WS_NO", length = 255)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 255)
    private String modifiedFacilityId;

}
