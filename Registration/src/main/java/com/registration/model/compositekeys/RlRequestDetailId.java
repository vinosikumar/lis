package com.registration.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RlRequestDetailId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SPECIMEN_NO", nullable = false, precision = 22)
    private Long specimenNo;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    // It's essential to override equals and hashCode for composite keys

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlRequestDetailId that = (RlRequestDetailId) o;
        return Objects.equals(specimenNo, that.specimenNo) && Objects.equals(testCode, that.testCode) && Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(patientId, that.patientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(specimenNo, testCode, operatingFacilityId, patientId);
    }
}
