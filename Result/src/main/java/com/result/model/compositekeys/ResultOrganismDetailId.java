package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class ResultOrganismDetailId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", length = 10, nullable = false)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "ORGANISM_CODE", length = 4, nullable = false)
    private String organismCode;

    @Column(name = "ANTIBIOTIC_GROUP_CODE", length = 4)
    private String antibioticGroupCode;

    @Column(name = "ANTIBIOTIC_CODE", length = 4)
    private String antibioticCode;

    @Column(name = "SEQ_FOR_DUP_ORG")
    private Long seqForDupOrg;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ResultOrganismDetailId that = (ResultOrganismDetailId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(specimenNo, that.specimenNo) && Objects.equals(patientId, that.patientId) && Objects.equals(groupTestCode, that.groupTestCode) && Objects.equals(testCode, that.testCode) && Objects.equals(organismCode, that.organismCode) && Objects.equals(antibioticGroupCode, that.antibioticGroupCode) && Objects.equals(antibioticCode, that.antibioticCode) && Objects.equals(seqForDupOrg, that.seqForDupOrg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, specimenNo, patientId, groupTestCode, testCode, organismCode, antibioticGroupCode, antibioticCode, seqForDupOrg);
    }
}

