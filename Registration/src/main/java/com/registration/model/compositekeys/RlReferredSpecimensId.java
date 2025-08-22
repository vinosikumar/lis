package com.registration.model.compositekeys;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class RlReferredSpecimensId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "REFERRED_LAB_CODE", length = 4, nullable = false)
    private String referredLabCode;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        RlReferredSpecimensId that = (RlReferredSpecimensId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) &&
                Objects.equals(testCode, that.testCode) &&
                Objects.equals(referredLabCode, that.referredLabCode) &&
                Objects.equals(specimenNo, that.specimenNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, testCode, referredLabCode, specimenNo);
    }
}
