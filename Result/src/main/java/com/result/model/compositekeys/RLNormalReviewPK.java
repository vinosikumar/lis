package com.result.model.compositekeys;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RLNormalReviewPK implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "SPECIMEN_NO")
	private Long specimenNo;

	@Column(name = "OPERATING_FACILITY_ID", length = 2)
	private String operatingFacilityId;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		RLNormalReviewPK that = (RLNormalReviewPK) o;
		return specimenNo.equals(that.specimenNo) && operatingFacilityId.equals(that.operatingFacilityId);
	}

	@Override
	public int hashCode() {
		return 31 * specimenNo.hashCode() + operatingFacilityId.hashCode();
	}
}
