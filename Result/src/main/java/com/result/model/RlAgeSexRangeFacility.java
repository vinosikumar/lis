package com.result.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
@Entity
@RequiredArgsConstructor
@Table(name = "RL_AGE_SEX_RANGE_FACILITY")
public class RlAgeSexRangeFacility {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "SEQ_NO", nullable = false, length = 50)
    private String seqNo;

    @Column(name = "TEST_CODE", nullable = false, length = 50)
    private String testCode;

    @Column(name = "SEX", length = 10)
    private String sex;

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

    @Column(name = "CALC_MIN_AGE_IN_DAYS")
    private Integer calcMinAgeInDays;

    @Column(name = "CALC_MAX_AGE_IN_DAYS")
    private Integer calcMaxAgeInDays;

    @Column(name = "LOW_VALUE_NORMAL")
    private Double lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Double highValueNormal;

    @Column(name = "PHYSICIAN_AGE_LOW_VALUE")
    private Double physicianAgeLowValue;

    @Column(name = "PHYSICIAN_AGE_HIGH_VALUE")
    private Double physicianAgeHighValue;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Double lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Double highValueCritical;

    @Column(name = "TEST_METHOD_CODE", length = 50)
    private String testMethodCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 50)
    private String operatingFacilityId;

    @Column(name = "ADDED_BY_ID", length = 50)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 50)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 50)
    private String modifiedFacilityId;
}

