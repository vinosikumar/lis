package com.user.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "SM_REPORT_SERVICE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmReportService {

    @Id
    @Column(name = "REPORT_SERVICE_ID", nullable = false, length = 50)
    private String reportServiceId;

    @Column(name = "REPORT_SERVICE_NAME", length = 100)
    private String reportServiceName;

    @Column(name = "APP_SERVER_IP", length = 100)
    private String appServerIp;

    @Column(name = "REMARKS", length = 255)
    private String remarks;

    @Temporal(TemporalType.DATE)
    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Temporal(TemporalType.DATE)
    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "EFF_STATUS", length = 20)
    private String effStatus;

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

    @Column(name = "REP_CFG_KEY", length = 100)
    private String repCfgKey;
}

