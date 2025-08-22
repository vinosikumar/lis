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
public class RlResultSnomedId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "GROUP_TEST_CODE", length = 10, nullable = false)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "SNOMED_CODE", length = 20)
    private String snomedCode;

    @Column(name = "SNOMED_CODE_2", length = 20)
    private String snomedCode2;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlResultSnomedId that = (RlResultSnomedId) o;
        return Objects.equals(patientId, that.patientId) && Objects.equals(specimenNo, that.specimenNo) && Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(groupTestCode, that.groupTestCode) && Objects.equals(testCode, that.testCode) && Objects.equals(snomedCode, that.snomedCode) && Objects.equals(snomedCode2, that.snomedCode2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, specimenNo, operatingFacilityId, groupTestCode, testCode, snomedCode, snomedCode2);
    }
}
