package com.result.model;

import com.result.model.compositekeys.TestQualityMasterId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_TEST_QUALITY_MAST")
public class TestQualityMaster {

    @EmbeddedId
    private TestQualityMasterId id;

    @Column(name = "QLTY_LOW_VALUE", precision = 22, scale = 0)
    private Long qltyLowValue;

    @Column(name = "QLTY_HIGH_VALUE", precision = 22, scale = 0)
    private Long qltyHighValue;

    @Column(name = "LAST_RESULT", precision = 22, scale = 0)
    private Long lastResult;

    @Column(name = "LAST_RESULT_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastResultDateTime;

    @Column(name = "CF_VARIATION", precision = 22, scale = 0)
    private Long cfVariation;

    @Column(name = "MEAN_VALUE", precision = 22, scale = 0)
    private Long meanValue;

    @Column(name = "STD_DEVIATION", precision = 22, scale = 0)
    private Long stdDeviation;

    @Column(name = "QUALITY_STATUS", length = 1)
    private String qualityStatus;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

}
