package com.result.model.compositekeys;

import jakarta.persistence.Column;

import java.io.Serializable;
import java.util.Objects;

public class RlUserDeptViewResultsId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 50, nullable = false)
    private String operatingFacilityId;

    @Column(name = "USER_ID", length = 50, nullable = false)
    private String userId;

    @Column(name = "SECTION_CODE", length = 50, nullable = false)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        RlUserDeptViewResultsId that = (RlUserDeptViewResultsId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId)
                && Objects.equals(userId, that.userId) && Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, userId,  sectionCode);
    }


}
