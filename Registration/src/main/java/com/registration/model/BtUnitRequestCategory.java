package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "BT_UNIT_REQUEST_CATEGORY")
public class BtUnitRequestCategory {

    @Id
    @Column(name = "ID", nullable = false, length = 50)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "CATEGORY_CODE", length = 4, nullable = false)
    private String categoryCode;

    @Column(name = "CATEGORY_REQUESTED")
    private Long categoryRequested;

    @Column(name = "CATEGORY_ALLOCATED")
    private Long categoryAllocated;

    @Column(name = "ALLOCATE_RETURN")
    private Long allocateReturn;

    @Column(name = "CATEGORY_REQD_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date categoryReqdDate;

    @Column(name = "PARTIALLY_ISSUED_YN", length = 1)
    private String partiallyIssuedYn;

    @Column(name = "AMEND_YN", length = 1)
    private String amendYn;

    @Column(name = "BUILT_PROD_UNIT_STAT_YN", length = 1)
    private String builtProdUnitStatYn;

    @Column(name = "PREV_REQUIRED_UNIT")
    private Long prevRequiredUnit;

    @Column(name = "REMARKS", length = 500)
    private String remarks;

    @Column(name = "PRODUCT_CODE", length = 10)
    private String productCode;

    @Column(name = "VOLUME")
    private Long volume;

    @Column(name = "VOLUME_UNIT", length = 4)
    private String volumeUnit;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "CANCEL_CODE", length = 4)
    private String cancelCode;

    @Column(name = "CANCELLED_REASON", length = 60)
    private String cancelledReason;

    @Column(name = "CANCELLED_BY_ID", length = 30)
    private String cancelledById;

    @Column(name = "CAN_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date canDateTime;

    @Column(name = "TRANSFUSE_EXPECT_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date transfuseExpectDateTime;

    @Column(name = "BYPASS_BLD_CONF_YN", length = 1)
    private String bypassBldConfYn;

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

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
