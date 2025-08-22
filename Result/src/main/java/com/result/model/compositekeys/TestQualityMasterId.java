package com.result.model.compositekeys;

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
public class TestQualityMasterId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE", length = 1, nullable = false)
    private String sectionCode;

    @Column(name = "QLTY_CODE", length = 4, nullable = false)
    private String qltyCode;

    @Column(name = "BATCH_ID", length = 20)
    private String batchId;

    @Column(name = "INST_CODE", length = 8)
    private String instCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TestQualityMasterId that = (TestQualityMasterId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(sectionCode, that.sectionCode) && Objects.equals(qltyCode, that.qltyCode) && Objects.equals(batchId, that.batchId) && Objects.equals(instCode, that.instCode) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, sectionCode, qltyCode, batchId, instCode, testCode);
    }
}
