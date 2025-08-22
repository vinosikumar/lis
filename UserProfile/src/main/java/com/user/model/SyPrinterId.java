package com.user.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "SY_PRINTER_ID")
public class SyPrinterId {

    @Id
    @Column(name = "PRINTER_ID", nullable = false)
    private String printerId;

    @Column(name = "PRINTER_NAME")
    private String printerName;

    @Column(name = "PRINTER_DRIVER")
    private String printerDriver;

    @Column(name = "DEST_QUEUE_NAME")
    private String destQueueName;

    @Column(name = "PRINTER_TYPE")
    private String printerType;

    @Column(name = "REPORT_SERVICE_ID")
    private String reportServiceId;

    @Column(name = "EFF_STATUS")
    private String effStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;


}

