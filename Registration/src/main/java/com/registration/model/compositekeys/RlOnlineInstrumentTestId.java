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
public class RlOnlineInstrumentTestId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "INSTRUMENT_CODE", length = 8, nullable = false)
    private String instrumentCode;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlOnlineInstrumentTestId that = (RlOnlineInstrumentTestId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(instrumentCode, that.instrumentCode) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, instrumentCode, testCode);
    }

}