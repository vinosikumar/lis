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
public class RlReticResultHdrId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlReticResultHdrId that = (RlReticResultHdrId) o;
        return Objects.equals(patientId, that.patientId) && Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(specimenNo, that.specimenNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, operatingFacilityId, specimenNo);
    }
}
