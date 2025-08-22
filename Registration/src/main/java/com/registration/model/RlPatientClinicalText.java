package com.registration.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class for RL_PATIENT_CLINICAL_TEXT table.
 */
@Entity
@Table(name = "RL_PATIENT_CLINICAL_TEXT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlPatientClinicalText {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID")
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO")
	private Long specimenNo;

	@Column(name = "PATIENT_ID")
	private String patientId;

	@Column(name = "CLINICAL_TEXT_CODE")
	private String clinicalTextCode;

	@Column(name = "CLINICAL_TEXT")
	private String clinicalText;

	@Column(name = "SERIAL_NO")
	private Long serialNo;

	@Column(name = "ORDER_QUESTIONNAIRE_YN")
	private String orderQuestionnaireYn;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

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