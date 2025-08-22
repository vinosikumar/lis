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
public class RlAssignToUsersId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", precision = 22)
    private Long specimenNo;

    @Column(name = "USER_ID", nullable = false, length = 30)
    private String userId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlAssignToUsersId that = (RlAssignToUsersId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(specimenNo, that.specimenNo) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, specimenNo, userId);
    }
}
