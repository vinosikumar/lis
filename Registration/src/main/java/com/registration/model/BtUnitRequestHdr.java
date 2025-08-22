package com.registration.model;

import com.registration.model.compositekeys.BtUnitRequestHdrId;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "BT_UNIT_REQUEST_HDR")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BtUnitRequestHdr {

    @EmbeddedId
    private BtUnitRequestHdrId id;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "PATIENT_CLASS", length = 2)
    private String patientClass;

    @Column(name = "SPEC_REGD_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date specRegdDateTime;

    @Column(name = "BLOOD_GROUP", length = 4)
    private String bloodGroup;

    @Column(name = "RHESUS_CODE", length = 4)
    private String rhesusCode;

    @Column(name = "COMMENT_CODE", length = 4)
    private String commentCode;

    @Column(name = "ANTIBODY_CODE1", length = 4)
    private String antibodyCode1;

    @Column(name = "ANTIBODY_CODE2", length = 4)
    private String antibodyCode2;

    @Column(name = "ANTIBODY_CODE3", length = 4)
    private String antibodyCode3;

    @Column(name = "ANTIBODY_CODE4", length = 4)
    private String antibodyCode4;

    @Column(name = "ANTIBODY_CODE5", length = 4)
    private String antibodyCode5;

    @Column(name = "MAX_DTL_LINE_NO")
    private Long maxDtlLineNo;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "BLDGRP_CONFIRMATION_YN", length = 1)
    private String bldgrpConfirmationYn;

    @Column(name = "EMERGENCY_YN", length = 1)
    private String emergencyYn;

    @Column(name = "EPISODE_TYPE", length = 1)
    private String episodeType;

    @Column(name = "EPISODE_NO")
    private Long episodeNo;

    @Column(name = "TFR_VISIT_NO")
    private Long tfrVisitNo;

    @Column(name = "SOURCE_TYPE", length = 1)
    private String sourceType;

    @Column(name = "SOURCE_CODE", length = 6)
    private String sourceCode;

    @Column(name = "CONSULTANT_CODE", length = 15)
    private String consultantCode;

    @Column(name = "BED_CLASS_CODE", length = 2)
    private String bedClassCode;

    @Column(name = "BILL_YN", length = 1)
    private String billYn;

    @Column(name = "STOP_ALLOCATE_UNITS_YN", length = 1)
    private String stopAllocateUnitsYn;

    @Column(name = "MAX_BILL_LINE_NO")
    private Long maxBillLineNo;

    @Column(name = "NN_SPECIMEN_YN", length = 1)
    private String nnSpecimenYn;

    @Column(name = "RARE_BLOOD_GROUP_YN", length = 1)
    private String rareBloodGroupYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
