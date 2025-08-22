package com.result.model.compositekeys;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class RlSpecimenFailForCountId implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Temporal(TemporalType.DATE)
	@Column(name = "REPORTED_DATE", nullable = false)
	private Date reportedDate;

	@Column(name = "REPORTED_BY", nullable = false)
	private String reportedBy;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;
}
