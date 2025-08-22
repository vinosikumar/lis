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
public class ReferInTestCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ReferInTestCodeId that = (ReferInTestCodeId) o;
        return Objects.equals(testCode, that.testCode) && Objects.equals(operatingFacilityId, that.operatingFacilityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCode, operatingFacilityId);
    }
}
