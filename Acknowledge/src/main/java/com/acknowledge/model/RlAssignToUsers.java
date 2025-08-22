package com.acknowledge.model;

import com.acknowledge.model.compositekeys.RlAssignToUsersId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_ASSIGN_TO_USERS")
public class RlAssignToUsers {

    @EmbeddedId
    private RlAssignToUsersId id;

    @Column(name = "ORDER_ID", length = 15)
    private String orderId;

    @Column(name = "DEFAULT_YN", length = 1)
    private String defaultYn;

    @Column(name = "SECTION_CODE", nullable = false, length = 2)
    private String sectionCode;

    @Column(name = "ASSIGN_STG", length = 3)
    private String assignStg;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
