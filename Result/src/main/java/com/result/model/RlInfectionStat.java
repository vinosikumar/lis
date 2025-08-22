package com.result.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;
import lombok.Data;

@Entity
@Table(name = "RL_INFECTION_STAT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlInfectionStat {

    @Id
    @Column(name = "ROWID")
    private String rowId; // Assuming ROWID is unique, but it's not explicitly in the table

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SOURCE_TYPE", nullable = false, length = 1)
    private String sourceType;

    @Column(name = "SOURCE_CODE", nullable = false, length = 6)
    private String sourceCode;

    @Column(name = "ORGANISM_CODE", length = 4)
    private String organismCode;

    @Column(name = "ANTIBIOTIC_CODE", length = 4)
    private String antibioticCode;

    @Column(name = "SENSITIVITY_IND", length = 1)
    private String sensitivityInd;

    @Column(name = "ORGANISM_REPORT_COUNT")
    private Integer organismReportCount;

    @Column(name = "ORGANISM_REPORT_DATE")
    private LocalDate organismReportDate;

    @Column(name = "INCLUDE_REPORT_YN", length = 1)
    private String includeReportYn;

    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;

    @Column(name = "SPECIMEN_NO", precision = 20)
    private Long specimenNo;

    @Column(name = "GROUP_TEST_CODE", length = 10)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDate addedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
