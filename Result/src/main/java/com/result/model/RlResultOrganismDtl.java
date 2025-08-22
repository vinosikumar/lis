package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RESULT_ORGANISM_DTL")
public class RlResultOrganismDtl {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "SPECIMEN_NO")
    private String specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "ORGANISM_CODE")
    private String organismCode;

    @Column(name = "ANTIBIOTIC_GROUP_CODE")
    private String antibioticGroupCode;

    @Column(name = "ANTIBIOTIC_CODE")
    private String antibioticCode;

    @Column(name = "SENSITIVITY_IND")
    private String sensitivityInd;
}
