package com.registration.model;

import com.registration.model.compositekeys.SyReportGenerateRequestId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SY_REPORT_GENERATE_REQUEST")
public class SyReportGenerateRequest {

	@EmbeddedId
	private SyReportGenerateRequestId id;

	@Column(name = "OPERATING_FACILITY_ID", length = 2)
	private String operatingFacilityId;

	@Column(name = "USER_ID", length = 30)
	private String userId;

	@Column(name = "MACHINE_NAME", length = 15)
	private String machineName;

	@Column(name = "WS_NO", length = 30)
	private String wsNo;

	@Column(name = "REQUEST_DATE")
	private java.util.Date requestDate;

	@Column(name = "REGENERATE_REQUEST_DATE")
	private java.util.Date regenerateRequestDate;

	@Column(name = "PGM_TYPE", length = 1)
	private String pgmType;

	@Column(name = "CMD_LINE_ARG", length = 1000)
	private String cmdLineArg;

	@Column(name = "REQUEST_STATUS", length = 1)
	private String requestStatus;

	@Column(name = "URGENT_INDICATOR", length = 1)
	private String urgentIndicator;

	@Column(name = "VIEW_FILE_TYPE", length = 1)
	private String viewFileType;

	@Column(name = "PRINT_SERVER_ID", length = 30)
	private String printServerId;

	@Column(name = "PRINTER_NAME", length = 60)
	private String printerName;

	@Column(name = "DEST_QUEUE_NAME", length = 60)
	private String destQueueName;

	@Column(name = "FAX_ID", length = 20)
	private String faxId;

	@Column(name = "MAIL_ID", length = 50)
	private String mailId;

	@Column(name = "PRINT_SEQ_NO")
	private Long printSeqNo;
}