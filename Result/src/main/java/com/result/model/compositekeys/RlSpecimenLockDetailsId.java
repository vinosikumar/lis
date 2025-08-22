package com.result.model.compositekeys;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class RlSpecimenLockDetailsId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "OPERATING_FACILITY_ID")
	private String operatingFacilityId;
	@Column(name = "SPECIMEN_NO")
	private String specimenNo;

	// It's essential to override equals and hashCode for composite keys
	
	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		RlSpecimenLockDetailsId that = (RlSpecimenLockDetailsId) o;
		return Objects.equals(operatingFacilityId, that.operatingFacilityId)
				&& Objects.equals(specimenNo, that.specimenNo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(operatingFacilityId, specimenNo);
	}
}
