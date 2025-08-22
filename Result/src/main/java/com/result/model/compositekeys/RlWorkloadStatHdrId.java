package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlWorkloadStatHdrId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "TRANS_DATE")
    private LocalDateTime transDate;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlWorkloadStatHdrId that = (RlWorkloadStatHdrId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(transDate, that.transDate) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, transDate, testCode);
    }
}