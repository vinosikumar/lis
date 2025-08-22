package com.result.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "RL_REFERRED_SPECIMENS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RlReferredSpecimens {

	@Id
	@Column(name = "ID")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO")
	private Long specimenNo;

	@Column(name = "PATIENT_ID", length = 20)
	private String patientId;

	@Column(name = "SECTION_CODE", length = 2)
	private String sectionCode;

	@Column(name = "REFERRED_LAB_CODE", length = 4)
	private String referredLabCode;

	@Column(name = "TEST_CODE", length = 10)
	private String testCode;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "EXPECTED_DATE")
	private Date expectedDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "SENT_DATE")
	private Date sentDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "RECD_DATE")
	private Date receivedDate;

	@Column(name = "GROUP_TEST_YN", length = 1)
	private String groupTestYn;

	@Column(name = "PROCESS_IN_HOUSE_YN", length = 1)
	private String processInHouseYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "PROCESS_IN_HOUSE_DATE")
	private Date processInHouseDate;

	@Column(name = "PROCESS_REMARKS", length = 500)
	private String processRemarks;

	@Column(name = "CANCELLED_YN", length = 1)
	private String cancelledYn;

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

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}
