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
public class BlAmReferralId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "REFERRAL_CODE", length = 6, nullable = false)
    private String referralCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        BlAmReferralId that = (BlAmReferralId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId)
                && Objects.equals(referralCode, that.referralCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, referralCode);
    }
}
