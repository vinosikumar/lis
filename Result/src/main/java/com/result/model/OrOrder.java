package com.result.model;

import java.util.Date;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER")
public class OrOrder {

	@Id
	@Column(name = "ORDER_ID", length = 15, nullable = false)
	public String orderId;

	@Column(name = "ORDER_TYPE_CODE", length = 4, nullable = false)
	public String orderTypeCode;

	@Column(name = "ORDER_CATEGORY", length = 2, nullable = false)
	public String orderCategory;

	@Column(name = "CONTR_SYS_ID", length = 2, nullable = false)
	public String contrSysId;

	@Column(name = "PATIENT_ID", length = 20, nullable = false)
	public String patientId;

	@Column(name = "PATIENT_CLASS", length = 2, nullable = false)
	public String patientClass;

	@Column(name = "ORDERING_FACILITY_ID", length = 2, nullable = false)
	public String orderingFacilityId;

	@Column(name = "ENCOUNTER_ID", nullable = false)
	public Long encounterId;

	@Column(name = "EPISODE_ID", nullable = false)
	public Long episodeId;

	@Column(name = "EPISODE_VISIT_NUM", nullable = false)
	public Integer episodeVisitNum;

	@Column(name = "SOURCE_TYPE", length = 1, nullable = false)
	public String sourceType;

	@Column(name = "SOURCE_CODE", length = 6, nullable = false)
	public String sourceCode;

	@Column(name = "DISCHARGE_IND", length = 1, nullable = false)
	public String dischargeInd;

	@Column(name = "ORD_DATE_TIME", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	public Date ordDateTime;

	@Column(name = "ORD_PRACT_ID", length = 15, nullable = false)
	public String ordPractId;

	@Column(name = "PRIORITY", length = 1, nullable = false)
	public String priority;

	@Column(name = "ORD_AUTH_REQD_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String ordAuthReqdYn;

	@Column(name = "ORD_AUTH_LEVEL", length = 1)
	public String ordAuthLevel;

	@Column(name = "ORD_AUTH_BY_PRACT_ID", length = 15)
	public String ordAuthByPractId;

	@Column(name = "ORD_AUTH_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	public Date ordAuthDateTime;

	@Column(name = "ORD_APPR_REQD_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String ordApprReqdYn;

	@Column(name = "ORD_APPR_BY_USER_ID", length = 30)
	public String ordApprByUserId;

	@Column(name = "ORD_APPR_DATE_TIME")
	public Date ordApprDateTime;

	@Column(name = "ORD_COSIGN_REQD_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String ordCosignReqdYn;

	@Column(name = "ORD_COSIGN_LEVEL", length = 1)
	public String ordCosignLevel;

	@Column(name = "ORD_COSIGN_BY_PRACT_ID", length = 15)
	public String ordCosignByPractId;

	@Column(name = "ORD_COSIGN_DATE_TIME")
	public Date ordCosignDateTime;

	@Column(name = "ORD_CONSENT_REQD_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String ordConsentReqdYn;

	@Column(name = "ORD_CONSENT_BY_ID", length = 30)
	public String ordConsentById;

	@Column(name = "ORD_CONSENT_BY_DATE_TIME")
	public Date ordConsentByDateTime;

	@Column(name = "ORD_PRINT_DATE_TIME")
	public Date ordPrintDateTime;

	@Column(name = "BILL_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String billYn;

	@Column(name = "CAN_REASON", length = 255)
	public String canReason;

	@Column(name = "CONT_ORDER_IND", length = 2)
	public String contOrderInd;

	@Column(name = "PERFORMING_FACILITY_ID", length = 2)
	public String performingFacilityId;

	@Column(name = "PERFORMING_SYS_ID", length = 2)
	public String performingSysId;

	@Column(name = "PERFORMING_DEPTLOC_TYPE", length = 1)
	public String performingDeptlocType;

	@Column(name = "PERFORMING_DEPTLOC_CODE", length = 6)
	public String performingDeptlocCode;

	@Column(name = "PERFORMING_PRACT_ID", length = 15)
	public String performingPractId;

	@Column(name = "PERFORMING_MED_ID", length = 10)
	public String performingMedId;

	@Column(name = "RESULT_AUTH_REQD_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String resultAuthReqdYn;

	@Column(name = "CHILD_ORDER_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String childOrderYn;

	@Column(name = "PARENT_ORDER_ID", length = 15)
	public String parentOrderId;

	@Column(name = "ORDER_SET_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String orderSetYn;

	@Column(name = "ORDER_SET_ID", length = 15)
	public String orderSetId;

	@Column(name = "IV_PREP_YN", length = 1)
	public String ivPrepYn;

	@Column(name = "ORDER_STATUS", length = 2)
	public String orderStatus;

	@Column(name = "RESULT_STATUS", length = 2)
	public String resultStatus;

	@Column(name = "ORDER_MODE", length = 4)
	public String orderMode;

	@Column(name = "ORDER_SET_CODE", length = 20)
	public String orderSetCode;

	@Column(name = "REGN_DATE_TIME")
	public Date regnDateTime;

	@Column(name = "REGN_PRACT_ID", length = 30)
	public String regnPractId;

	@Column(name = "HAS_SEC_ORDER_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String hasSecOrderYn;

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false, columnDefinition = "VARCHAR2(30) DEFAULT 'USER'")
	public String addedById;

	@Column(name = "ADDED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	public Date addedDate;

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false, columnDefinition = "VARCHAR2(30) DEFAULT 'USER'")
	public String modifiedById;

	@Column(name = "MODIFIED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	public Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	public String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	public String modifiedFacilityId;

	@Column(name = "CATALOG_SPLTY_CODE", length = 4)
	public String catalogSpltyCode;

	@Column(name = "REP_GROUP_REF", length = 30)
	public String repGroupRef;

	@Column(name = "CUST_REPORT_ID", length = 30)
	public String custReportId;

	@Column(name = "PREV_ORDER_STATUS", length = 2)
	public String prevOrderStatus;

	@Column(name = "REROUTE_REASON", length = 2000)
	public String rerouteReason;

	@Column(name = "REROUTE_DONE_BY", length = 30)
	public String rerouteDoneBy;

	@Column(name = "REROUTE_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	public Date rerouteDateTime;

	@Column(name = "HOME_LEAVE_MEDN_YN", length = 1, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String homeLeaveMednYn;

	@Column(name = "CATEGORY_NUMBER", length = 30)
	public String categoryNumber;

	@Column(name = "ORDER_MSG_FLAG", length = 1)
	public String orderMsgFlag;

	@Column(name = "OP_DISCH_IND", length = 1)
	public String opDischInd;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	public String dataLifeCycleFlag;

	@Column(name = "ORD_QUOTA_LIMIT_YN", length = 1, nullable = false, columnDefinition = "VARCHAR2(1) DEFAULT 'N'")
	public String ordQuotaLimitYn;
}
