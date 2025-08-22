package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "BT_PARAM")
public class ScreenPatientIdBtParam {

	@Id
	@Column(name = "ID")
	private Long id;

	@Column(name = "FATE_CODE_POOLED")
	private String fateCodePooled;

	@Column(name = "FATE_CODE_ALTERED")
	private String fateCodeAltered;

	@Column(name = "CENTRE_CODE_POOLED")
	private String centreCodePooled;

	@Column(name = "FATE_CODE_ALIQUOT")
	private String fateCodeAliquot;

	@Column(name = "ALIQUOT_REMARKS")
	private String aliquotRemarks;

	@Column(name = "DEFAULT_VOLUME")
	private Integer defaultVolume;

	@Column(name = "VOLUME_UNIT")
	private String volumeUnit;

	@Column(name = "COMMENT_CODE")
	private String commentCode;

	@Column(name = "EMER_COMMENT_CODE")
	private String emerCommentCode;

	@Column(name = "GRACE_PERIOD")
	private Integer gracePeriod;

	@Column(name = "UNIT_AUDIT_LOG_YN")
	private String unitAuditLogYn;

	@Column(name = "UNIT_INTO_STOCK_YN")
	private String unitIntoStockYn;

	@Column(name = "MESSAGE_LINE")
	private String messageLine;

	@Column(name = "FOOTER_LINE_1")
	private String footerLine1;

	@Column(name = "FOOTER_LINE_2")
	private String footerLine2;

	@Column(name = "REPORT_PAGE_LENGTH")
	private Integer reportPageLength;

	@Column(name = "TIME_PER_FOR_SPEC_IN_HRS")
	private Integer timePerForSpecInHrs;

	@Column(name = "CONF_BLOOD_TYPE_REQ_YN")
	private String confBloodTypeReqYn;

	@Column(name = "SOURCE_CODE")
	private String sourceCode;

	@Column(name = "CONSULTANT_CODE")
	private String consultantCode;

	@Column(name = "SCREEN_PATIENT_ID")
	private String screenPatientId;

	@Column(name = "PRINT_TAGS_YN")
	private String printTagsYn;

	@Column(name = "TIME_PER_FOR_RES_IN_HRS")
	private Integer timePerForResInHrs;

	@Column(name = "ANTIBODY_SCRN_LETTER")
	private String antibodyScrnLetter;

	@Column(name = "REQUEST_UNIT_LETTER")
	private String requestUnitLetter;

	@Column(name = "XMATCH_RESULT_BEFORE_TRANS_YN")
	private String xmatchResultBeforeTransYn;

	@Column(name = "ISSUE_WITHOUT_COLL_SLIP_YN")
	private String issueWithoutCollSlipYn;

	@Column(name = "MULTIPLE_ALLOCATION_YN")
	private String multipleAllocationYn;

	@Column(name = "AUTO_RELEASE_OF_UNIT_YN")
	private String autoReleaseOfUnitYn;

	@Column(name = "USE_NN_PERM_BLOOD_SUBS_YN")
	private String useNnPermBloodSubsYn;

	@Column(name = "COMPN_TAG_DESC")
	private String compnTagDesc;

	@Column(name = "XMTCH_TAG_DESC")
	private String xmtchTagDesc;

	@Column(name = "EMERG_TAG_DESC")
	private String emergTagDesc;

	@Column(name = "FATE_CODE_PAR_TRAN")
	private String fateCodeParTran;

	@Column(name = "EMERG_TAG_DESC2")
	private String emergTagDesc2;

	@Column(name = "CONF_BLOOD_TYPE_BY_OPER_YN")
	private String confBloodTypeByOperYn;

	@Column(name = "VALIDATE_ANTIBODY_PRESENCE_IND")
	private String validateAntibodyPresenceInd;

	@Column(name = "ANTIBODY_SCRN_LETTER_LOC_LANG")
	private String antibodyScrnLetterLocLang;

	@Column(name = "REQUEST_UNIT_LETTER_LOC_LANG")
	private String requestUnitLetterLocLang;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "ADDED_FACILITY_ID")
	private String addedFacilityId;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "MODIFIED_FACILITY_ID")
	private String modifiedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "FATE_CODE_FOR_ISSUE_EXTERNAL")
	private String fateCodeForIssueExternal;

	@Column(name = "ALLOC_BY_BATCH_YN")
	private String allocByBatchYn;

	@Column(name = "TIME_PER_FOR_MOD_RES_IN_HRS")
	private Integer timePerForModResInHrs;

	@Column(name = "LICENCE_NO")
	private String licenceNo;

	@Column(name = "XMATCH_LEGEND_IN_COMP_REP")
	private String xmatchLegendInCompRep;

	@Column(name = "PRINT_COMPATIBILITY_REP")
	private String printCompatibilityRep;

	@Column(name = "FATE_CODE_REFER_UNIT")
	private String fateCodeReferUnit;

	@Column(name = "FATE_CODE_REJECTED")
	private String fateCodeRejected;

	@Column(name = "EMERG_TAG_DESC3")
	private String emergTagDesc3;

	@Column(name = "TRANSFUSION_TAG_2PAGE_YN")
	private String transfusionTag2PageYn;

	@Column(name = "CHR_FRM_SECOND_X_MATCH_YN")
	private String chrFrmSecondXMatchYn;

	@Column(name = "STOP_ISSUE_XMATCH_YN")
	private String stopIssueXmatchYn;

	@Column(name = "REFUND_BLD_BAG_DUR")
	private Double refundBldBagDur;

	@Column(name = "VIEW_MIG_PAT_HIST")
	private String viewMigPatHist;

	@Column(name = "DEFAULT_TEMP_MEASURE_IN")
	private String defaultTempMeasureIn;

	@Column(name = "DEFAULT_TEMP_MANDATORY")
	private String defaultTempMandatory;

	@Column(name = "UNIT_REPORT_TEXT")
	private String unitReportText;
}
