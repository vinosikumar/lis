package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_INFECTION_CONTROL")
public class InfectionControl {

	@Id
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "ANTIBIOTIC_CODE", length = 4)
	private String antibioticCode;

	@Column(name = "SENSITIVITY_IND", length = 1)
	private String sensitivityInd;

	@Column(name = "INFECT_DURATION")
	private Integer infectDuration;

	@Column(name = "ORGANISM_COUNT")
	private Integer organismCount;

	@Column(name = "ORGANISM_START_DATE")
	private java.util.Date organismStartDate;

	@Column(name = "TOTAL_REPORT_COUNT")
	private Integer totalReportCount;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	private java.util.Date addedDate;

	@Column(name = "MODIFIED_DATE")
	private java.util.Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;

	@Column(name = "STATUS", length = 1)
	private String status;

	@Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
	private String operatingFacilityId;

	@Column(name = "SOURCE_CODE", length = 6, nullable = false)
	private String sourceCode;

	@Column(name = "SOURCE_TYPE", length = 1, nullable = false)
	private String sourceType;

	@Column(name = "ORGANISM_CODE", length = 4)
	private String organismCode;
}
