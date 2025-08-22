package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_DIFF_RESULT_HDR")
public class DiffResultHeader {

	@Id
	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "PATIENT_ID", nullable = false, length = 20)
	private String patientId;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Column(name = "SPEC_REGD_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	private Date specRegdDateTime;

	@Column(name = "ADDED_BY_ID", nullable = false, length = 30)
	private String addedById;

	@Column(name = "ADDED_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "CANCELLED_YN", length = 1)
	private String cancelledYn = "N";

	@Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
	private String modifiedFacilityId;

	@Column(name = "STATUS", length = 1)
	private String status;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;

}
