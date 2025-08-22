package com.result.model.compositekeys;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@EqualsAndHashCode
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RLRulesOnSpecimenPK implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Column(name = "SPECIMEN_NO")
	private Long specimenNo;

	@Column(name = "OPERATING_FACILITY_ID", length = 2)
	private String operatingFacilityId;

	@Column(name = "TEST_CODE", length = 10)
	private String testCode;

	// Constructors, equals(), hashCode() methods omitted for brevity
}