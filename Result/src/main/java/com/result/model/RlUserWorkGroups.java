package com.result.model;

import com.result.model.compositekeys.RlUserWorkGroupsId;
import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Data
@Table(name = "RL_USER_WORK_GROUPS")
public class RlUserWorkGroups {

    @EmbeddedId
    private RlUserWorkGroupsId id;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = true)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = true)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = true)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = true)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = true)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = true)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = true)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = true)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1, nullable = false)
    private String status;

}
