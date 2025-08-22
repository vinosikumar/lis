package com.testbase.model;

import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.util.Date;

@Data
@Entity
@Table(name = "SY_UOM")
public class SyUom {

    @Id
    @Column(name = "UOM_CODE", nullable = false)
    private String uomCode;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "PUR_UOM_YN")
    private String purUomYn;

    @Column(name = "STOCK_UOM_YN")
    private String stockUomYn;

    @Column(name = "SALE_UOM_YN")
    private String saleUomYn;

    @Column(name = "DOSAGE_UOM_YN")
    private String dosageUomYn;

    @Column(name = "STRENGTH_UOM_YN")
    private String strengthUomYn;

    @Column(name = "QTY_UOM_YN")
    private String qtyUomYn;

    @Column(name = "EFF_STATUS")
    private String effStatus;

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

