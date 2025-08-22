package com.user.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Data
@Entity
@Table(name = "SM_REPORT_GROUP")
public class SmReportGroup {

    @Id
    @Column(name = "REPORT_GROUP_ID", length = 50)
    private String reportGroupId;

    @Column(name = "REPORT_SERVICE_ID", nullable = false, length = 50)
    private String reportServiceId;

    @Column(name = "SHORT_DESC", length = 255)
    private String shortDesc;

    @Column(name = "DFLT_PRINTER_ID", length = 50)
    private String defaultPrinterId;

    @Column(name = "DFLT_NO_OF_COPIES")
    private Integer defaultNoOfCopies;

    @Column(name = "EFF_DATE_FROM")
    @Temporal(TemporalType.DATE)
    private Date effectiveDateFrom;

    @Column(name = "EFF_DATE_TO")
    @Temporal(TemporalType.DATE)
    private Date effectiveDateTo;

    @Column(name = "EFF_STATUS", length = 20)
    private String effectiveStatus;

    @Column(name = "ADDED_BY_ID", length = 50)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWorkstationNo;

    @Column(name = "ADDED_FACILITY_ID", length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 50)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWorkstationNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 50)
    private String modifiedFacilityId;



    @Column(name = "LONG_DESC", length = 500)
    private String longDesc;
}

