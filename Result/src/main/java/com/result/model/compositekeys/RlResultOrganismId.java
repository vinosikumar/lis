package com.result.model.compositekeys;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class RlResultOrganismId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "GROUP_TEST_CODE")
    private String groupTestCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "ORGANISM_CODE")
    private String organismCode;
}