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
public class OnlineReportsId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "OPERATING_FACILITY_ID")
	private String operatingFacilityId;

	@Column(name = "ONLINE_PRINT_NAME")
	private String onlinePrintName;

	@Column(name = "SOURCE_TYPE")
	private String sourceType;

	@Column(name = "SOURCE_CODE")
	private String sourceCode;

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		OnlineReportsId that = (OnlineReportsId) o;
		return Objects.equals(operatingFacilityId, that.operatingFacilityId)
				&& Objects.equals(onlinePrintName, that.onlinePrintName) && Objects.equals(sourceType, that.sourceType)
				&& Objects.equals(sourceCode, that.sourceCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(operatingFacilityId, onlinePrintName, sourceType, sourceCode);
	}
}
