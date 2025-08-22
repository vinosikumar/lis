package com.acknowledge.model.compositekeys;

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
public class UserDepartmentId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "USER_ID", nullable = false)
    private String userId;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserDepartmentId that = (UserDepartmentId) o;
        return Objects.equals(userId, that.userId) && Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, operatingFacilityId, sectionCode);
    }
}
