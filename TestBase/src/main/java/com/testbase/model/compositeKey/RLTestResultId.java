package com.testbase.model.compositeKey;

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
public class RLTestResultId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "SPECIMEN_NO")
    private String specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "GROUP_TEST_CODE")
    private String groupTestCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RLTestResultId that = (RLTestResultId) o;
        return Objects.equals(patientId, that.patientId) &&
                Objects.equals(specimenNo, that.specimenNo) &&
                Objects.equals(operatingFacilityId, that.operatingFacilityId) &&
                Objects.equals(groupTestCode, that.groupTestCode) &&
                Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, specimenNo, operatingFacilityId, groupTestCode, testCode);
    }
}