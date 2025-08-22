package com.result.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "RL_SPECIMEN_ANATOMY_DTLS") // Replace with the actual table name
public class RlSpecimenAnatomyDtls {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "specimen_seq")
    @SequenceGenerator(name = "specimen_seq", sequenceName = "ISEQ$$_92324", allocationSize = 1)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false, precision = 20, scale = 0)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "ANATOMY_SITE_CODE", length = 4)
    private String anatomySiteCode;

    @Column(name = "TISSUE_DESC_CODE", length = 4)
    private String tissueDescCode;

    @Column(name = "TISSUE_DESC", length = 40)
    private String tissueDesc;

    @Column(name = "ANATOMY_SLIDE_NO", length = 5)
    private String anatomySlideNo;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private LocalDate addedDate;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private LocalDate modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
