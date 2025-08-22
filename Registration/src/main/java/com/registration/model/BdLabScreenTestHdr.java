package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Data
@Entity
@Table(name = "BD_LAB_SCREEN_TEST_HDR")
public class BdLabScreenTestHdr {

    @Id
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "DONOR_ID")
    private String donorId;

    @Column(name = "DONATION_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date donationDate;

    @Column(name = "UNIT_NO")
    private String unitNo;

    @Column(name = "PRODUCT_CODE")
    private String productCode;

    @Column(name = "SAMPLE_TYPE")
    private String sampleType;

    @Column(name = "SOURCE_CODE")
    private String sourceCode;

    @Column(name = "CONSULTANT_CODE")
    private String consultantCode;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "SAMPLE_TYPE_STAGE")
    private String sampleTypeStage;
}
