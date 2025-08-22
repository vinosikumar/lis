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
public class RlOnlineInstrumentId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "INSTRUMENT_CODE", length = 8, nullable = false)
    private String instrumentCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE", length = 1, nullable = false)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlOnlineInstrumentId that = (RlOnlineInstrumentId) o;
        return Objects.equals(instrumentCode, that.instrumentCode) && Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(instrumentCode, operatingFacilityId, sectionCode);
    }
}
