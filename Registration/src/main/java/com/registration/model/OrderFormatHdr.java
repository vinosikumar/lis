package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "OR_ORDER_FORMAT_HDR")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderFormatHdr {

    @Id
    @Column(name = "FORMAT_ID")
    private String formatId;

    @Column(name = "FORMAT_LEVEL")
    private String formatLevel;

    @Column(name = "ELEMENT_TYPE")
    private String elementType;

    @Column(name = "ORDER_CATEGORY")
    private String orderCategory;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "SYS_USER_DEF_IND")
    private String sysUserDefInd;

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
