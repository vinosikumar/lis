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
public class RlUserWorkGroupsId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "USER_ID", length = 30, nullable = false)
    private String userId;

    @Column(name = "OUTST_WORK_GROUP_CODE", length = 4, nullable = false)
    private String outstWorkGroupCode;

    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RlUserWorkGroupsId)) return false;
        RlUserWorkGroupsId that = (RlUserWorkGroupsId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) &&
                Objects.equals(userId, that.userId) &&
                Objects.equals(outstWorkGroupCode, that.outstWorkGroupCode) &&
                Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, userId, outstWorkGroupCode, sectionCode);
    }

}
