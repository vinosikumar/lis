package com.registration.model.compositekeys;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BdUnitTestDtlId implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @Column(name = "UNIT_NO", nullable = false)
    private String unitNo;

    @Column(name = "PRODUCT_CODE", nullable = false)
    private String productCode;

    @Column(name = "TEST_CODE", nullable = false)
    private String testCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BdUnitTestDtlId that = (BdUnitTestDtlId) o;
        return Objects.equals(unitNo, that.unitNo) && Objects.equals(productCode, that.productCode) && Objects.equals(testCode, that.testCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(unitNo, productCode, testCode);
    }
}