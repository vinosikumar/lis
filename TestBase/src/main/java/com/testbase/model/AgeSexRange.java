package com.testbase.model;


import com.testbase.model.compositeKey.RlAgeSexRangeForIntervalTest;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_AGE_SEX_RANGE")
public class AgeSexRange {

    @EmbeddedId
    private RlAgeSexRangeForIntervalTest id;

    @Column(name = "MIN_AGE_IN_DAYS")
    private Integer minAgeInDays;

    @Column(name = "MIN_AGE_IN_MONTHS")
    private Integer minAgeInMonths;

    @Column(name = "MIN_AGE_IN_YEARS")
    private Integer minAgeInYears;

    @Column(name = "MAX_AGE_IN_DAYS")
    private Integer maxAgeInDays;

    @Column(name = "MAX_AGE_IN_MONTHS")
    private Integer maxAgeInMonths;

    @Column(name = "MAX_AGE_IN_YEARS")
    private Integer maxAgeInYears;


    @Column(name = "LOW_VALUE_NORMAL")
    private Double lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Double highValueNormal;

    @Column(name = "PHYSICIAN_AGE_LOW_VALUE")
    private Double physicianAgeLowValue;

    @Column(name = "PHYSICIAN_AGE_HIGH_VALUE")
    private Double physicianAgeHighValue;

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

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 30)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 30)
    private String modifiedFacilityId;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Double lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Double highValueCritical;


}