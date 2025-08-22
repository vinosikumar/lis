package com.patient.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SM_APPL_USER", schema = "IBAEHIS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmApplUser {

	@Id
	@Column(name = "APPL_USER_ID", length = 30, nullable = false)
	private String applUserId;

	@Column(name = "APPL_USER_NAME", length = 255, nullable = false)
	private String applUserName;

	@Column(name = "APPL_USER_PASSWORD", length = 255)
	private String applUserPassword;

	@Column(name = "PIN_NO", length = 255)
	private String pinNo;

	@Column(name = "EFF_DATE_FROM")
	@Temporal(TemporalType.DATE)
	private Date effDateFrom;

	@Column(name = "EFF_DATE_TO")
	@Temporal(TemporalType.DATE)
	private Date effDateTo;

	@Column(name = "LANGUAGE_ID", length = 255, columnDefinition = "VARCHAR2(255 CHAR) DEFAULT 'en'")
	private String languageId;

	@Column(name = "FUNC_ROLE", length = 255)
	private String funcRole;

	@Column(name = "FUNC_ROLE_ID", length = 255)
	private String funcRoleId;

	@Column(name = "ORA_RSRC_GROUP_ID", length = 255)
	private String oraRsrcGroupId;

	@Column(name = "RESP_GROUP_ID", length = 255)
	private String respGroupId;

	@Column(name = "REP_FACILITY_ID", length = 255)
	private String repFacilityId;

	@Column(name = "CONTACT_TEL_NO", length = 255)
	private String contactTelNo;

	@Column(name = "CONTACT_FAX_NO", length = 255)
	private String contactFaxNo;

	@Column(name = "RES_TEL_NO", length = 255)
	private String resTelNo;

	@Column(name = "MOBILE_TEL_NO", length = 255)
	private String mobileTelNo;

	@Column(name = "EMAIL_ID", length = 255)
	private String emailId;

	@Column(name = "WS_NO", length = 255)
	private String wsNo;

	@Column(name = "FIRST_LOGIN_YN", length = 255, nullable = false, columnDefinition = "VARCHAR2(255 CHAR) DEFAULT 'Y'")
	private String firstLoginYn;

	@Column(name = "MULTI_FACILITY_ACCESS_YN", length = 255, nullable = false, columnDefinition = "VARCHAR2(255 CHAR) DEFAULT 'N'")
	private String multiFacilityAccessYn;

	@Column(name = "REPORTS_HOME_DIR", length = 255)
	private String reportsHomeDir;

	@Column(name = "EMPLOYEE_NO", length = 255)
	private String employeeNo;

	@Column(name = "REMARKS", length = 255)
	private String remarks;

	@Column(name = "PREFERRED_STYLE", length = 255)
	private String preferredStyle;

	@Column(name = "EFF_STATUS", length = 255, nullable = false)
	private String effStatus;

	@Column(name = "ADDED_BY_ID", length = 255, nullable = false, columnDefinition = "VARCHAR2(255 CHAR) DEFAULT USER")
	private String addedById;

	@Column(name = "ADDED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 255, nullable = false)
	private String addedAtWsNo;

	@Column(name = "MODIFIED_BY_ID", length = 255, nullable = false, columnDefinition = "VARCHAR2(255 CHAR) DEFAULT USER")
	private String modifiedById;

	@Column(name = "MODIFIED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 255, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "APPL_USER_LONG_NAME", length = 300)
	private String applUserLongName;

	@Column(name = "ACTIVE_DIR_ID", length = 255)
	private String activeDirId;

	@Column(name = "DISABLE_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	private Date disableDateTime;

	@Column(name = "ENABLE_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	private Date enableDateTime;
}