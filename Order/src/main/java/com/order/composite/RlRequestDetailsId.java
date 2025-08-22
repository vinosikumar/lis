package com.order.composite;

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
public class RlRequestDetailsId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

	// It's essential to override equals and hashCode for composite keys

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		RlRequestDetailsId that = (RlRequestDetailsId) o;
		return Objects.equals(patientId, that.patientId) && Objects.equals(specimenNo, that.specimenNo)
				&& Objects.equals(testCode, that.testCode) && Objects.equals(operatingFacilityId, that.operatingFacilityId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(patientId, specimenNo, testCode, operatingFacilityId);
	}
}
