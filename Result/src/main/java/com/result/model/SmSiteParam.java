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
@Table(name = "SM_SITE_PARAM")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmSiteParam {

	@Id
	@Column(name = "SITE_ID", length = 2, nullable = false)
	private String siteId;

	@Column(name = "SITE_NAME", length = 30, nullable = false)
	private String siteName;

	@Column(name = "ADDR_LINE1_PROMPT", length = 15)
	private String addrLine1Prompt;

	@Column(name = "ADDR_LINE1_ORDER")
	private Integer addrLine1Order;

	@Column(name = "ADDR_LINE1_APPL_YN", length = 1)
	private String addrLine1ApplYn;

	@Column(name = "ADDR_LINE2_PROMPT", length = 15)
	private String addrLine2Prompt;

	@Column(name = "ADDR_LINE2_ORDER")
	private Integer addrLine2Order;

	@Column(name = "ADDR_LINE2_APPL_YN", length = 1)
	private String addrLine2ApplYn;

	@Column(name = "ADDR_LINE3_PROMPT", length = 15)
	private String addrLine3Prompt;

	@Column(name = "ADDR_LINE3_ORDER")
	private Integer addrLine3Order;

	@Column(name = "ADDR_LINE3_APPL_YN", length = 1)
	private String addrLine3ApplYn;

	@Column(name = "ADDR_LINE4_PROMPT", length = 15)
	private String addrLine4Prompt;

	@Column(name = "ADDR_LINE4_ORDER")
	private Integer addrLine4Order;

	@Column(name = "ADDR_LINE4_APPL_YN", length = 1)
	private String addrLine4ApplYn;

	@Column(name = "RES_AREA_PROMPT", length = 15)
	private String resAreaPrompt;

	@Column(name = "RES_AREA_ORDER")
	private Integer resAreaOrder;

	@Column(name = "RES_AREA_APPL_YN", length = 1)
	private String resAreaApplYn;

	@Column(name = "RES_TOWN_PROMPT", length = 15)
	private String resTownPrompt;

	@Column(name = "RES_TOWN_ORDER")
	private Integer resTownOrder;

	@Column(name = "RES_TOWN_APPL_YN", length = 1)
	private String resTownApplYn;

	@Column(name = "REGION_PROMPT", length = 15)
	private String regionPrompt;

	@Column(name = "REGION_ORDER")
	private Integer regionOrder;

	@Column(name = "REGION_APPL_YN", length = 1)
	private String regionApplYn;

	@Column(name = "POSTAL_CODE_PROMPT", length = 15)
	private String postalCodePrompt;

	@Column(name = "POSTAL_CODE_ORDER")
	private Integer postalCodeOrder;

	@Column(name = "POSTAL_CODE_APPL_YN", length = 1)
	private String postalCodeApplYn;

	@Column(name = "WS_BY_IP_NAME", length = 1, nullable = false)
	private String wsByIpName = "N";

	@Column(name = "CHANGE_WS_AT_FCY_YN", length = 1, nullable = false)
	private String changeWsAtFcyYn = "N";

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false)
	private String addedById;

	@Column(name = "DISPLAY_USER_NAME_YN", length = 1, nullable = false)
	private String displayUserNameYn = "Y";

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE", nullable = false)
	private Date addedDate = new Date();

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "POSTAL_CODE_LINK_YN", length = 1, nullable = false)
	private String postalCodeLinkYn = "Y";

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE", nullable = false)
	private Date modifiedDate = new Date();

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Lob
	@Column(name = "SITE_LOGO_LOGIN_SCREEN")
	private byte[] siteLogoLoginScreen;

	@Column(name = "CUSTOMER_ID", length = 10)
	private String customerId;

	@Column(name = "RESTRICT_FCY_BY_CURR_DB_YN", length = 1, nullable = false)
	private String restrictFcyByCurrDbYn = "N";

	@Column(name = "ENFORCE_PASSWORD_POLICY_YN", length = 1, nullable = false)
	private String enforcePasswordPolicyYn = "N";

	@Column(name = "CASE_SENSITIVE_PASSWORD_YN", length = 1, nullable = false)
	private String caseSensitivePasswordYn = "N";

	@Column(name = "ALLOWED_SPL_CHAR_IN_PASSWORD", length = 15, nullable = false)
	private String allowedSplCharInPassword = "_~$^*`?-[]";

	@Column(name = "PASSWORD_LENGTH_MIN", nullable = false)
	private Integer passwordLengthMin = 5;

	@Column(name = "PASSWORD_LENGTH_MAX", nullable = false)
	private Integer passwordLengthMax = 10;

	@Column(name = "FIRST_LOGIN_CHANGE_PASSWORD_YN", length = 1, nullable = false)
	private String firstLoginChangePasswordYn = "Y";

	@Column(name = "CHANGE_PASSWORD_MANDATORY_YN", length = 1, nullable = false)
	private String changePasswordMandatoryYn = "N";

	@Column(name = "GSTIN_SITE", length = 20)
	private String gstinSite;

	@Column(name = "MULTIPLE_LOGIN_ALLOWED_YN", length = 1, nullable = false)
	private String multipleLoginAllowedYn = "Y";

	@Column(name = "UNLOCK_USER_SESSION_HRS")
	private Integer unlockUserSessionHrs;

	@Column(name = "SPL_NUR_UNIT_TO_ENABLE_YN", length = 1, nullable = false)
	private String splNurUnitToEnableYn = "Y";

	@Column(name = "NATID_MAND_PRACT_OTHSTAFF_YN", length = 1, nullable = false)
	private String natidMandPractOthstaffYn = "N";

	@Column(name = "DIS_USER_VAL")
	private Integer disUserVal;

	@Column(name = "NUMERIC_USER_ID_YN", length = 1)
	private String numericUserIdYn;
}
