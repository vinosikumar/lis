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
public class PatientReorderTestId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PatientReorderTestId that = (PatientReorderTestId) o;
        return Objects.equals(patientId, that.patientId) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, testCode);
    }
}
