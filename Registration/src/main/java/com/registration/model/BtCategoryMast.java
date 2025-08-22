package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@Entity
@Table(name = "BT_CATEGORY_MAST")
public class BtCategoryMast {

    @Id
    @Column(name = "CATEGORY_CODE", length = 4, nullable = false)
    private String categoryCode;

    @Column(name = "LONG_DESC", length = 40, nullable = false)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15, nullable = false)
    private String shortDesc;

    @Column(name = "BLDGRP_CONFM_REQD_YN", length = 1)
    private String bldgrpConfmReqdYn;

    @Column(name = "RED_CELL_CATEGORY_YN", length = 1)
    private String redCellCategoryYn;

    @Column(name = "CROSS_MATCH_YN", length = 1)
    private String crossMatchYn;

    @Column(name = "MAX_AGE_RANGE")
    private Long maxAgeRange;

    @Column(name = "MIN_AGE_RANGE")
    private Long minAgeRange;

    @Column(name = "RJCT_STORE_LOCATION_CODE", length = 4)
    private String rjctStoreLocationCode;

    @Column(name = "STORE_INSTR_CODE", length = 4)
    private String storeInstrCode;

    @Column(name = "STORE_LOCATION_CODE", length = 4)
    private String storeLocationCode;

    @Column(name = "APHERESIS_PRODUCT_YN", length = 1)
    private String apheresisProductYn;

    @Column(name = "COMP_DERIVATIVE_IND", length = 2)
    private String compDerivativeInd;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;
}
