package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SY_PROC_MSG")
public class SyProcMsg {

    @Id
    @Column(name = "PROC_ID", length = 30, nullable = false)
    private String procId;

    @Column(name = "MSG_NUM", length = 6, nullable = false)
    private String msgNum = "000000"; // Default value

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "FAILED_PROC_ID", length = 30)
    private String failedProcId;

    @Column(name = "APP_MSG", length = 4000)
    private String appMsg;

    @Column(name = "ERR_MSG", length = 4000)
    private String errMsg;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MSG_DATE_TIME")
    private Date msgDateTime;

    @Column(name = "APP_KEY", length = 4000)
    private String appKey;
}

