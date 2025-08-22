package com.result.model;

import com.result.model.compositekeys.RlReferredTestCodeId;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "RL_REFERRED_TEST_CODE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlReferredTestCode {

   @EmbeddedId
   private RlReferredTestCodeId id;

    @Column(name = "LEAD_TIME")
    private Long leadTime;

    @Column(name = "REMARKS1", length = 40)
    private String remarks1;

    @Column(name = "REMARKS2", length = 40)
    private String remarks2;

    @Column(name = "REMARKS3", length = 40)
    private String remarks3;

    @Column(name = "REMARKS4", length = 40)
    private String remarks4;

    @Column(name = "UNITS", length = 3)
    private String units;

    @Column(name = "TEST_CHARGE")
    private BigDecimal testCharge;

    @Column(name = "LOCAL_CURR_CODE", length = 4)
    private String localCurrCode;

    @Column(name = "LOCAL_CURR_RATE")
    private BigDecimal localCurrRate;

    @Column(name = "FOREIGN_CURR_CODE", length = 4)
    private String foreignCurrCode;

    @Column(name = "FOREIGN_CURR_RATE")
    private BigDecimal foreignCurrRate;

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

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;
}
