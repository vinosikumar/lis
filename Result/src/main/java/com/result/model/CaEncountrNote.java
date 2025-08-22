package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CA_ENCNTR_NOTE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaEncountrNote {

	@Id
	@Column(name = "ACCESSION_NUM", length = 24, nullable = false)
	private String accessionNum;

	@Column(name = "FACILITY_ID", length = 2, nullable = false)
	private String facilityId;

	@Column(name = "PATIENT_ID", length = 20, nullable = false)
	private String patientId;

	@Column(name = "PATIENT_CLASS", length = 2, nullable = false)
	private String patientClass;

	@Column(name = "ENCOUNTER_ID", nullable = false)
	private String encounterId;

	@Column(name = "EVENT_TYPE_CAPTION", length = 30)
	private String eventTypeCaption;

	@Column(name = "NOTE_TYPE",  length = 4, nullable = false)
	private String noteType;

	@Column(name = "SERVICE_CODE", length = 4, nullable = false)
	private String serviceCode;

	@Column(name = "EVENT_CLASS", length = 4, nullable = false)
	private String eventClass;

	@Column(name = "SECURITY_LEVEL", length = 1)
	private String securityLevel;

	@Column(name = "AMENDMENT_TYPE", length = 1)
	private String amendmentType;

	@Column(name = "EVENT_DATE_CAPTION")
	private String eventDateCaption;

	@Column(name = "EVENT_DATE_TIME", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date eventDateTime;

	@Column(name = "EVENT_PERF_BY_CAPTION")
	private String eventPerfByCaption;

	@Column(name = "PERFORMED_BY_ID")
	private String performedById;

	@Column(name = "EVENT_TITLE_CAPTION")
	private String eventTitleCaption;

	@Column(name = "EVENT_TITLE_DESC")
	private String eventTitleDesc;

	@Column(name = "EXT_IMAGE_OBJ_ID")
	private String extImageObjId;

	@Column(name = "EXT_IMAGE_APPL_ID")
	private String extImageApplId;

	@Column(name = "EVENT_AUTH_BY_CAPTION")
	private String eventAuthByCaption;

	@Column(name = "AUTHORIZED_BY_ID")
	private String authorizedById;

	@Column(name = "AUTHORIZED_DATE_TIME", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date authorizedDateTime;

	@Column(name = "LAST_AMENDED_BY_ID")
	private String lastAmendedById;

	@Column(name = "LAST_AMENDED_DATE_TIME", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastAmendedDateTime;

	@Column(name = "MARKED_IN_ERROR_BY_ID")
	private String markedInErrorById;

	@Column(name = "MARKED_IN_ERROR_DATE_TIME", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date markedInErrorDateTime;

	@Column(name = "EVENT_STATUS_CAPTION")
	private String eventStatusCaption;

	@Column(name = "EVENT_STATUS")
	private String eventStatus;

	@Column(name = "ENCNTR_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date encounterDate;

	@Column(name = "CONTR_MOD_ACCESSION_NUM")
	private String contrModAccessionNum;

	@Column(name = "NOTE_CONTENT", columnDefinition = "CLOB")
	@Lob
	private String noteContent;

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false)
	private String addedById;

	@Column(name = "ADDED_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;

	@Column(name = "DOC_REF_ID", length = 200)
	private String docRefId;

	@Column(name = "CONTR_OTH_ACCESSION_NUM")
	private String contrOthAccessionNum;

	@Column(name = "MYHIX_DOC_ID")
	private String myhixDocId;

	@Column(name = "MYHIX_SEND_YN")
	private String myhixSendYn;

	@Column(name = "NOTES_COPIED_YN")
	private String notesCopiedYn;

	@Column(name = "MARKED_IN_REJECT_BY_ID")
	private String markedInRejectById;

	@Column(name = "MARKED_IN_REJECT_DATE_TIME")
	private Date markedInRejectDateTime;

	@Column(name = "COMPRESS_NOTE_CONTENT_YN", length = 1)
	private String compressNoteContentYn;

	@Column(name = "COMPRESS_NOTE_CONTENT", columnDefinition = "BLOB")
	private byte[] compressNoteContent;

	@Column(name = "DATA_LIFE_CYCLE_FLAG")
	private String dataLifeCycleFlag;
}
