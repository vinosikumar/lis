package com.result.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entity class representing the RL_PATIENT_MARKERS table.
 */
@Entity
@Data
@Table(name = "RL_PATIENT_MARKERS")
public class RlPatientMarkers {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rl_patient_markers_seq")
	@SequenceGenerator(name = "rl_patient_markers_seq", sequenceName = "ISEQ$$_93237", allocationSize = 1)
	private Long id;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "PATIENT_ID", nullable = false)
	private String patientId;

	@Column(name = "TEST_CODE", nullable = false)
	private String testCode;

	@Column(name = "OPERATING_FACILITY_ID")
	private String operatingFacilityId;

	@Column(name = "NUMERIC_PREFIX")
	private String numericPrefix;

	@Column(name = "TEST_RESULT")
	private String testResult;

	@Column(name = "RESULT_COMMENT_CODE1")
	private String resultCommentCode1;

	@Column(name = "RESULT_COMMENT_DESC1")
	private String resultCommentDesc1;

	@Column(name = "RESULT_TYPE_IND")
	private String resultTypeInd;

	@Column(name = "RESULT_DATE_TIME")
	private LocalDateTime resultDateTime;

	@Column(name = "PREV_DELTA_RESULT")
	private String prevDeltaResult;

	@Column(name = "REQUEST_DATE_TIME")
	private LocalDateTime requestDateTime;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	private LocalDateTime addedDate;

	@Column(name = "MODIFIED_DATE")
	private LocalDateTime modifiedDate;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID")
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID")
	private String modifiedFacilityId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG")
	private String dataLifeCycleFlag;

}
