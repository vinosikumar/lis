package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_SMS_NOTI_CRES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RLSmsNotiCres {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rlSmsNotiCresSeqGen")
	@SequenceGenerator(name = "rlSmsNotiCresSeqGen", sequenceName = "IBAEHIS.ISEQ$$_89798", allocationSize = 1)
	@Column(name = "ID", nullable = false)
	private Long id;

	@NotNull
	@Column(name = "OPERATING_FACILITY_ID", length = 2)
	private String operatingFacilityId;

	@NotNull
	@Column(name = "PATIENT_NAME", length = 100)
	private String patientName;

	@NotNull
	@Column(name = "PATIENT_ID", length = 20)
	private String patientId;

	@NotNull
	@Column(name = "PRACTITIONER_ID", length = 2000)
	private String practitionerId;

	@NotNull
	@Column(name = "SPECIMEN_NO", length = 20)
	private String specimenNo;

	@NotNull
	@Column(name = "SOURCE_TYPE", length = 1)
	private String sourceType;

	@NotNull
	@Column(name = "SOURCE_CODE", length = 6)
	private String sourceCode;

	@NotNull
	@Column(name = "SECTION_CODE", length = 1)
	private String sectionCode;

	@NotNull
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "RELEASED_DATE_TIME")
	private Date releasedDateTime;

	@NotNull
	@Column(name = "TEST_CODE", length = 10)
	private String testCode;

	@NotNull
	@Column(name = "NUMERIC_RESULT", length = 15)
	private String numericResult;

	@Column(name = "TEST_UNITS", length = 10)
	private String testUnits;

	@Column(name = "SMS_SUB_STATUS", length = 1)
	private String smsSubStatus;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "SMS_SUB_DATE_TIME")
	private Date smsSubDateTime;

	@Column(name = "SMS_SUB_ERR", length = 4000)
	private String smsSubErr;

	@Column(name = "SMS_SENT_STATUS_CODE")
	private Long smsSentStatusCode;

	@Column(name = "SMS_SENT_STATUS_MESSAGE", length = 4000)
	private String smsSentStatusMessage;

	@Column(name = "SMS_RESPONSE_ID", length = 100)
	private String smsResponseId;

	@Column(name = "SMS_DELIVERY_STATUS", length = 1)
	private String smsDeliveryStatus;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "SMS_DELIVERY_DATE_TIME")
	private Date smsDeliveryDateTime;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2)
	private String modifiedFacilityId;

	@Column(name = "ENCOUNTER_ID")
	private Long encounterId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}
