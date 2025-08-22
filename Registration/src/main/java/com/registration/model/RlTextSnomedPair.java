package com.registration.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;

/**
 * Entity class representing the RL_TEXT_SNOMED_PAIR table.
 */
@Entity
@Data
@Table(name = "RL_TEXT_SNOMED_PAIR")
public class RlTextSnomedPair {

	@Id
	@Column(name = "ID", nullable = false, length = 50)
	private Long id;

	@Column(name = "RESULT_TEXT_CODE", nullable = false, length = 50)
	private String resultTextCode;

	@Column(name = "SECTION_CODE", length = 50)
	private String sectionCode;

	@Column(name = "SNOMED_CODE_1", length = 50)
	private String snomedCode1;

	@Column(name = "SNOMED_CODE_2", length = 50)
	private String snomedCode2;

	@Column(name = "ADDED_BY_ID", length = 50)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 50)
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "MODIFIED_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 50)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 50)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 50)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 50)
	private String modifiedFacilityId;

	@Column(name = "STATUS", length = 10)
	private String status;
}
