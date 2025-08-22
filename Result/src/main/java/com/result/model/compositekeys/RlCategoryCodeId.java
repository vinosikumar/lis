package com.result.model.compositekeys;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlCategoryCodeId {
    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;
    @Column(name = "CATEGORY_CODE", nullable = false, length = 2)
    private String categoryCode;
    @Column(name = "SECTION_CODE", nullable = false, length = 2)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        RlCategoryCodeId that = (RlCategoryCodeId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) &&
                Objects.equals(categoryCode, that.categoryCode) &&
                Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, categoryCode, sectionCode);
    }
}
