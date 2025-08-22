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
public class RlPatientMarkersId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PATIENT_ID", nullable = false)
    private String patientId;

    @Column(name = "TEST_CODE", nullable = false)
    private String testCode;

    @Column(name = "RESULT_TYPE_IND")
    private String resultTypeInd;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlPatientMarkersId that = (RlPatientMarkersId) o;
        return Objects.equals(patientId, that.patientId) && Objects.equals(testCode, that.testCode) && Objects.equals(resultTypeInd, that.resultTypeInd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, testCode, resultTypeInd);
    }
}
