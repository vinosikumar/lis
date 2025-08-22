package com.result.model;

import com.result.model.compositekeys.RlUserDeptViewResultsId;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_USER_DEPT_VIEW_RESULTS")
public class RlUserDeptViewResults {

    @EmbeddedId
    private RlUserDeptViewResultsId id;

    @Column(name = "VIEW_CONFIDENTIAL_YN", length = 1, nullable = false)
    private String viewConfidentialYn;

    @Column(name = "ADDED_BY_ID", length = 50)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 50)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 50)
    private String modifiedFacilityId;

}