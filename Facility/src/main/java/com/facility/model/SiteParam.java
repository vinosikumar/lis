package com.facility.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Represents the SM_SITE_PARAM table, storing site-specific configuration details.
 * <p>
 * This entity class maps the columns in the SM_SITE_PARAM table, including site parameters,
 * address information, and various configuration flags for a site.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_SITE_PARAM")
public class SiteParam {
    @Id
    @Column(name = "SITE_ID", nullable = false)
    private String siteId;

    @Column(name = "SITE_NAME")
    private String siteName;

    @Column(name = "ADDR_LINE1_PROMPT")
    private String addrLine1Prompt;

    @Column(name = "ADDR_LINE1_ORDER")
    private Integer addrLine1Order;

    @Column(name = "ADDR_LINE1_APPL_YN")
    private String addrLine1Appl;

    @Column(name = "ADDR_LINE2_PROMPT")
    private String addrLine2Prompt;

    @Column(name = "ADDR_LINE2_ORDER")
    private Integer addrLine2Order;

    @Column(name = "ADDR_LINE2_APPL_YN")
    private String addrLine2Appl;

    @Column(name = "ADDR_LINE3_PROMPT")
    private String addrLine3Prompt;

    @Column(name = "ADDR_LINE3_ORDER")
    private Integer addrLine3Order;

    @Column(name = "ADDR_LINE3_APPL_YN")
    private String addrLine3Appl;

    @Column(name = "ADDR_LINE4_PROMPT")
    private String addrLine4Prompt;

    @Column(name = "ADDR_LINE4_ORDER")
    private Integer addrLine4Order;

    @Column(name = "ADDR_LINE4_APPL_YN")
    private String addrLine4Appl;

    @Column(name = "RES_AREA_PROMPT")
    private String resAreaPrompt;

    @Column(name = "RES_AREA_ORDER")
    private Integer resAreaOrder;

    @Column(name = "RES_AREA_APPL_YN")
    private String resAreaAppl;

    @Column(name = "RES_TOWN_PROMPT")
    private String resTownPrompt;

    @Column(name = "RES_TOWN_ORDER")
    private Integer resTownOrder;

    @Column(name = "RES_TOWN_APPL_YN")
    private String resTownAppl;

    @Column(name = "REGION_PROMPT")
    private String regionPrompt;

    @Column(name = "REGION_ORDER")
    private Integer regionOrder;

    @Column(name = "REGION_APPL_YN")
    private String regionAppl;

    @Column(name = "POSTAL_CODE_PROMPT")
    private String postalCodePrompt;

    @Column(name = "POSTAL_CODE_ORDER")
    private Integer postalCodeOrder;

    @Column(name = "POSTAL_CODE_APPL_YN")
    private String postalCodeAppl;

    @Column(name = "WS_BY_IP_NAME")
    private String wsByIpName;

    @Column(name = "CHANGE_WS_AT_FCY_YN")
    private String changeWsAtFcy;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "DISPLAY_USER_NAME_YN")
    private String displayUserName;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "POSTAL_CODE_LINK_YN")
    private String postalCodeLink;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "SITE_LOGO_LOGIN_SCREEN")
    private byte[] siteLogoLoginScreen;

    @Column(name = "CUSTOMER_ID")
    private String customerId;

    @Column(name = "RESTRICT_FCY_BY_CURR_DB_YN")
    private String restrictFcyByCurrDb;

    @Column(name = "ENFORCE_PASSWORD_POLICY_YN")
    private String enforcePasswordPolicy;

    @Column(name = "CASE_SENSITIVE_PASSWORD_YN")
    private String caseSensitivePassword;

    @Column(name = "ALLOWED_SPL_CHAR_IN_PASSWORD")
    private String allowedSplCharInPassword;

    @Column(name = "PASSWORD_LENGTH_MIN")
    private Integer passwordLengthMin;

    @Column(name = "PASSWORD_LENGTH_MAX")
    private Integer passwordLengthMax;

    @Column(name = "FIRST_LOGIN_CHANGE_PASSWORD_YN")
    private String firstLoginChangePassword;

    @Column(name = "CHANGE_PASSWORD_MANDATORY_YN")
    private String changePasswordMandatory;

    @Column(name = "GSTIN_SITE")
    private String gstinSite;

    @Column(name = "MULTIPLE_LOGIN_ALLOWED_YN")
    private String multipleLoginAllowed;

    @Column(name = "UNLOCK_USER_SESSION_HRS")
    private Integer unlockUserSessionHrs;

    @Column(name = "SPL_NUR_UNIT_TO_ENABLE_YN")
    private String splNurUnitToEnable;

    @Column(name = "NATID_MAND_PRACT_OTHSTAFF_YN")
    private String natidMandPractOthstaff;

    @Column(name = "DIS_USER_VAL")
    private Integer disUserVal;
}

