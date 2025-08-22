package com.result.model.compositekeys;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Embeddable
public class PrEncounterId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Column(name = "FACILITY_ID", nullable = false, length = 2)
	private String facilityId;

	@Column(name = "ENCOUNTER_ID", nullable = false)
	private Long encounterId;

}
