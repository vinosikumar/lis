package com.testbase.model;

import com.testbase.model.compositeKey.RLReferInTestCodeId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_REFER_IN_TEST_CODE")
public class RLReferInTestCode {

    @EmbeddedId
    private RLReferInTestCodeId id;

    @Column(name = "LEAD_TIME")
    private Double leadTime;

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

    @Column(name = "EFF_STATUS", length = 1)
    private String effStatus;

    @Column(name = "REFERRED_TEST_YN", length = 1)
    private String referredTestYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "TEST_METHOD_CODE", length = 4)
    private String testMethodCode;

}
