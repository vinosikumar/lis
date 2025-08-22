package com.registration.model.compositekeys;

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
public class RlDupTestInsertId implements Serializable {

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", length = 50)
    private String specimenNo;

    @Column(name = "PATIENT_ID", nullable = false, length = 50)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", nullable = false, length = 20)
    private String groupTestCode;

    @Column(name = "TEST_CODE", nullable = false, length = 20)
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlDupTestInsertId that = (RlDupTestInsertId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(specimenNo, that.specimenNo) && Objects.equals(patientId, that.patientId) && Objects.equals(groupTestCode, that.groupTestCode) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, specimenNo, patientId, groupTestCode, testCode);
    }
}
