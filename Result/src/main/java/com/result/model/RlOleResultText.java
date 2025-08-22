package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_OLE_RESULT_TEXT")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RlOleResultText {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false, unique = true)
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

	@Column(name = "SERIAL_NO")
	private Integer serialNo;

	@Column(name = "TEMPLATE_NAME", length = 15)
	private String templateName;

	@Column(name = "RESULT_FILE_ID", length = 65)
	private String resultFileId;

	@Lob
	@Column(name = "RESULT_DATA")
	private byte[] resultData;

	@Column(name = "MODIFY_LOG_SEQ_NO")
	private Long modifyLogSeqNo;

	@Lob
	@Column(name = "RESULT_DATA_HTML")
	private String resultDataHtml;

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

	@Column(name = "COMPRESS_NOTE_CONTENT_YN", length = 2)
	private String compressNoteContentYn;

	@Lob
	@Column(name = "RESULT_DATA_HTML_COMPRESS")
	private byte[] resultDataHtmlCompress;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}
