package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlTechnicianReviewId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof RlTechnicianReviewId))
			return false;
		RlTechnicianReviewId that = (RlTechnicianReviewId) o;
		return Objects.equals(specimenNo, that.specimenNo)
				&& Objects.equals(operatingFacilityId, that.operatingFacilityId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(specimenNo, operatingFacilityId);
	}
}
