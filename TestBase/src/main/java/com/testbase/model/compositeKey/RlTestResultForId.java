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
public class RlTestResultForId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "PATIENT_ID")
    private String patientId;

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
        RlTestResultForId that = (RlTestResultForId) o;
        return Objects.equals(specimenNo, that.specimenNo) &&
                Objects.equals(patientId, that.patientId) &&
                Objects.equals(operatingFacilityId, that.operatingFacilityId)&&
                Objects.equals(groupTestCode, that.groupTestCode) &&
                Objects.equals(testCode, that.testCode) ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(specimenNo, patientId, operatingFacilityId, groupTestCode, testCode);
    }
}

