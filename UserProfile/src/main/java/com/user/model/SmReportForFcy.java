package com.user.model;

import com.user.model.compositeKeys.SmReportForScyId;
import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Table(name = "SM_REPORT_FOR_FCY")
@Data
public class SmReportForFcy {


    @EmbeddedId
    private SmReportForScyId id;

    @Column(name = "REPORT_GROUP_ID", length = 50)
    private String reportGroupId;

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

