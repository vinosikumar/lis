package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_DELTA_ORGANISM")
public class RlDeltaOrganism {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "SPECIMEN_DATE")
    @Temporal(TemporalType.DATE)
    private Date specimenDate;

    @Column(name = "ORGANISM_CODE", length = 4)
    private String organismCode;

    @Column(name = "ANTIBIOTIC_CODE", length = 4)
    private String antibioticCode;

    @Column(name = "SENSITIVITY_IND", length = 1)
    private String sensitivityInd;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;
}
