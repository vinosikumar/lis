package com.testbase.model.compositeKey;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestHeaderId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RequestHeaderId that = (RequestHeaderId) o;
        return Objects.equals(specimenNo, that.specimenNo) && Objects.equals(operatingFacilityId, that.operatingFacilityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(specimenNo, operatingFacilityId);
    }
}
