package com.result.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;


@Data
@Entity
@Table(name = "RL_RULES_ON_SPECIMEN")
public class RLRulesOnSpecimen {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rl_rules_on_specimen_seq")
	@SequenceGenerator(name = "rl_rules_on_specimen_seq", sequenceName = "ISEQ$$_90155", allocationSize = 1)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO", nullable = false)
	private Long specimenNo;

	@Column(name = "TEST_CODE", length = 10, nullable = false)
	private String testCode;

	@Column(name = "RULE_CODE", length = 10)
	private String ruleCode;

	@Column(name = "REFLEX_TEST_CODE", length = 10)
	private String reflexTestCode;

	@Column(name = "RULE_TECH_STATUS", length = 1)
	private String ruleTechStatus;

	@Column(name = "RULE_PATH_STATUS", length = 1)
	private String rulePathStatus;

	@Temporal(TemporalType.DATE)
	@Column(name = "TEST_RELEASED_DATE")
	private Date testReleasedDate;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Temporal(TemporalType.DATE)
	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2)
	private String modifiedFacilityId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}