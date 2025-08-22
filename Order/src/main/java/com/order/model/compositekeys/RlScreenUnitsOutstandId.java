package com.order.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class RlScreenUnitsOutstandId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "UNIT_NO", length = 20, nullable = false)
    private String unitNo;

    @Column(name = "PRODUCT_CODE", length = 10, nullable = false)
    private String productCode;

    @Column(name = "SAMPLE_TYPE", length = 2)
    private String sampleType;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlScreenUnitsOutstandId that = (RlScreenUnitsOutstandId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(unitNo, that.unitNo) && Objects.equals(productCode, that.productCode) && Objects.equals(sampleType, that.sampleType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, unitNo, productCode, sampleType);
    }
}
