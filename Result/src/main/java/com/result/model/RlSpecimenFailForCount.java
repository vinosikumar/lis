package com.result.model;

import java.util.Date;

import com.result.model.compositekeys.RlSpecimenFailForCountId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_SPECIMEN_FAIL_FOR_COUNT")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlSpecimenFailForCount {

	@EmbeddedId
	private RlSpecimenFailForCountId id;

	@Column(name = "PATIENT_ID", nullable = false, length = 20)
	private String patientId;

	@Column(name = "SECTION_CODE", nullable = false, length = 2)
	private String sectionCode;

	@Column(name = "EPISODE_TYPE", nullable = false, length = 2)
	private String episodeType;

	@Column(name = "SPEC_RULE_COUNT")
	private Integer specRuleCount;

	@Temporal(TemporalType.DATE)
	@Column(name = "RECALL_LETTER_DATE")
	private Date recallLetterDate;

	@Column(name = "RECALL_LETTER_BY", length = 30)
	private String recallLetterBy;

	@Column(name = "REVIEW_FAILURE_INDICATOR", length = 2)
	private String reviewFailureIndicator;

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
