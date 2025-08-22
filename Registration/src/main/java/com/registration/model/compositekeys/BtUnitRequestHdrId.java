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
public class BtUnitRequestHdrId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BtUnitRequestHdrId that = (BtUnitRequestHdrId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(specimenNo, that.specimenNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, specimenNo);
    }
}
