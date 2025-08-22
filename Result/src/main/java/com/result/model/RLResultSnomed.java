package com.result.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "RL_RESULT_SNOMED")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RLResultSnomed {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "PATIENT_ID", nullable = false, length = 20)
	private String patientId;

	@Column(name = "GROUP_TEST_CODE", nullable = false, length = 10)
	private String groupTestCode;

	@Column(name = "TEST_CODE", nullable = false, length = 10)
	private String testCode;

	@Column(name = "SNOMED_CODE", length = 20)
	private String snomedCode;

	@Column(name = "SNOMED_MARKER_CODE_1", length = 1)
	private String snomedMarkerCode1;

	@Column(name = "USER_MARKER_CODE_1", length = 4)
	private String userMarkerCode1;

	@Column(name = "SNOMED_CODE_2", length = 20)
	private String snomedCode2;

	@Column(name = "SNOMED_MARKER_CODE_2", length = 1)
	private String snomedMarkerCode2;

	@Column(name = "USER_MARKER_CODE_2", length = 4)
	private String userMarkerCode2;

	@Column(name = "SERIAL_NO")
	private Integer serialNo;

	@Column(name = "MODIFY_LOG_SEQ_NO")
	private Long modifyLogSeqNo;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
	private String modifiedFacilityId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}
