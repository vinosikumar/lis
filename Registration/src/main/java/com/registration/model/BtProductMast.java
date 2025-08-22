package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@Entity
@Table(name = "BT_PRODUCT_MAST")
public class BtProductMast {

    @Id
    @Column(name = "PRODUCT_CODE", length = 10, nullable = false)
    private String productCode;

    @Column(name = "LONG_DESC", length = 40, nullable = false)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15, nullable = false)
    private String shortDesc;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "STOCK_UNIT", length = 4)
    private String stockUnit;

    @Column(name = "SPECIMEN_REQD_YN", length = 1)
    private String specimenReqdYn;

    @Column(name = "EXPIRY_PERIOD")
    private Long expiryPeriod;

    @Column(name = "EXPIRY_PERIOD_UNIT", length = 3)
    private String expiryPeriodUnit;

    @Column(name = "CATEGORY", length = 4)
    private String category;

    @Column(name = "CROSS_MATCH_YN", length = 1)
    private String crossMatchYn;

    @Column(name = "BLNG_SERV_CODE", length = 10)
    private String blngServCode;

    @Column(name = "MIN_CHARGEABLE_VOLUME")
    private Long minChargeableVolume;

    @Column(name = "POOLED_PRODUCT_YN", length = 1)
    private String pooledProductYn;

    @Column(name = "DEFAULT_VOLUME")
    private Long defaultVolume;

    @Column(name = "VOLUME_UNIT", length = 4)
    private String volumeUnit;

    @Column(name = "BARCODE_VALUE", length = 20)
    private String barcodeValue;

    @Column(name = "UNIT_NO_GEN_YN", length = 1)
    private String unitNoGenYn;

    @Column(name = "UNIT_NO_LENGTH")
    private Long unitNoLength;

    @Column(name = "UNIT_NEXT_NUM")
    private Long unitNextNum;

    @Column(name = "SECURITY_LEVEL", length = 1)
    private String securityLevel;

    @Column(name = "MAX_TIME_OUT_OF_BT")
    private Long maxTimeOutOfBt;

    @Column(name = "TIME_OUT_UNITS", length = 1)
    private String timeOutUnits;

    @Column(name = "ORDER_CATALOG_CODE", length = 20)
    private String orderCatalogCode;

    @Column(name = "SPECIMEN_TYPE_CODE", length = 4)
    private String specimenTypeCode;

    @Column(name = "RAW_PRODUCT_YN", length = 1)
    private String rawProductYn;

    @Column(name = "BLDGRP_CONFM_REQD_YN", length = 1)
    private String bldGrpConfmReqdYn;

    @Column(name = "PROCESSING_YN", length = 1)
    private String processingYn;

    @Column(name = "STORE_LOCATION_CODE", length = 4)
    private String storeLocationCode;

    @Column(name = "COMP_DERIVATIVE_IND", length = 2)
    private String compDerivativeInd;

    @Column(name = "MIN_AGE_RANGE")
    private Long minAgeRange;

    @Column(name = "MAX_AGE_RANGE")
    private Long maxAgeRange;

    @Column(name = "RJCT_STORE_LOCATION_CODE", length = 4)
    private String rjctStoreLocationCode;

    @Column(name = "APHERESIS_PRODUCT_YN", length = 1)
    private String apheresisProductYn;

    @Column(name = "STORE_INSTR_CODE", length = 4)
    private String storeInstrCode;

    @Column(name = "REFUND_ON_RETURN_YN", length = 1)
    private String refundOnReturnYn;

    @Column(name = "NO_OF_LABELS")
    private Long noOfLabels;

    @Column(name = "UNIT_NO_PREFIX", length = 6)
    private String unitNoPrefix;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "PRODUCT_BARCODE_CODE", length = 15)
    private String productBarcodeCode;

    @Column(name = "PRODUCT_BARCODE_MESS1", length = 400)
    private String productBarcodeMess1;

    @Column(name = "PRODUCT_BARCODE_MESS2", length = 400)
    private String productBarcodeMess2;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "BYPASS_BLD_CONF_YN", length = 1)
    private String bypassBldConfYn;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "SCREENING_TYPE", length = 2)
    private String screeningType;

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

    @Column(name = "SPECIFIC_GRAVITY")
    private Long specificGravity;

    @Column(name = "BLOOD_BAG_PRINT_IND", length = 2)
    private String bloodBagPrintInd;

    @Column(name = "ALLOW_EXPIRY_DATE_CHANGE_YN", length = 1)
    private String allowExpiryDateChangeYn;

    @Column(name = "EXP_DATE_MN_YN", length = 1)
    private String expDateMnYn;

    @Column(name = "ISBT_UNIT_NEXT_NUM")
    private Long isbtUnitNextNum;
}
