package com.registration.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class RlReferredTestCodeId  implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "REFERRED_LAB_CODE", length = 4, nullable = false)
    private String referredLabCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlReferredTestCodeId that = (RlReferredTestCodeId) o;
        return Objects.equals(testCode, that.testCode) && Objects.equals(referredLabCode, that.referredLabCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCode, referredLabCode);
    }
}
