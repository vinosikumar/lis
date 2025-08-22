package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "IP_ADMISSION_TYPE_LANG_VW")
public class IpAdmissionTypeLangVw {

    @Id
    @Column(name = "ADMISSION_TYPE_CODE", length = 2, nullable = false)
    private String admissionTypeCode;

    @Column(name = "LANGUAGE_ID", length = 2, nullable = false)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordby;

    @Column(name = "LONG_DESC", length = 100)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 100)
    private String shortDesc;

    @Column(name = "PATIENT_CLASS", length = 2)
    private String patientClass;

    @Column(name = "ADM_TYPE_IND", length = 1)
    private String admTypeInd;

    @Column(name = "EFF_STATUS", length = 1)
    private String effStatus;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;
}

