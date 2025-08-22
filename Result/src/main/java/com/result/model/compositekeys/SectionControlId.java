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
public class SectionControlId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "OPERATING_FACILITY_ID")
	private String operatingFacilityId;

	@Column(name = "SECTION_CODE")
	private String sectionCode;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		SectionControlId that = (SectionControlId) o;
		return Objects.equals(operatingFacilityId, that.operatingFacilityId)
				&& Objects.equals(sectionCode, that.sectionCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(operatingFacilityId, sectionCode);
	}
}
