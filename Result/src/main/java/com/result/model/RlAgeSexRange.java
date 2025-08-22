package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_AGE_SEX_RANGE table.
 * <p>
 * This table is used to manage status for test code.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_AGE_SEX_RANGE")
public class RlAgeSexRange {

    @Id
    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "SEX", length = 1)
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
    private Integer lowValueNormal;

    @Column(name = "HIGH_VALUE_NORMAL")
    private Integer highValueNormal;

    @Column(name = "PHYSICIAN_AGE_LOW_VALUE")
    private Integer physicianAgeLowValue;

    @Column(name = "PHYSICIAN_AGE_HIGH_VALUE")
    private Integer physicianAgeHighValue;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Integer lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Integer highValueCritical;

    @Column(name = "TEST_METHOD_CODE", length = 4)
    private String testMethodCode;

    @Column(name = "SEQ_NO", length = 3)
    private String seqNo;
}
