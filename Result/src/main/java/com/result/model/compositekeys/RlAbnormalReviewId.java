package com.result.model.compositekeys;

import java.io.Serializable;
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
public class RlAbnormalReviewId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		RlAbnormalReviewId that = (RlAbnormalReviewId) o;
		return Objects.equals(specimenNo, that.specimenNo)
				&& Objects.equals(operatingFacilityId, that.operatingFacilityId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(specimenNo, operatingFacilityId);
	}
}
