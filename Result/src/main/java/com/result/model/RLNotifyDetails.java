package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_NOTIFY_DETAILS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RLNotifyDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private String specimenNo;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "NOTIFY_CODE")
    private String notifyCode;

    @Column(name = "NOTIFY_TEXT")
    private String notifyText;

    @Column(name = "NOTIFY_BY")
    private String notifyBy;

    @Column(name = "NOTIFY_TO")
    private String notifyTo;

    @Column(name = "NOTIFY_DATE_TIME")
    private Date notifyDateTime;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;
}
