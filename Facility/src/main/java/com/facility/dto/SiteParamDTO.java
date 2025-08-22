package com.facility.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object (DTO) for SM_SITE_PARAM.
 * <p>
 * This DTO is used for transferring data between layers, including all the fields
 * from the SM_SITE_PARAM table for site configuration.
 * </p>
 */
@Data
public class SiteParamDTO {

    private String siteId;
    private String siteName;
    private String addrLine1Prompt;
    private Integer addrLine1Order;
    private String addrLine1Appl;
    private String addrLine2Prompt;
    private Integer addrLine2Order;
    private String addrLine2Appl;
    private String addrLine3Prompt;
    private Integer addrLine3Order;
    private String addrLine3Appl;
    private String addrLine4Prompt;
    private Integer addrLine4Order;
    private String addrLine4Appl;
    private String resAreaPrompt;
    private Integer resAreaOrder;
    private String resAreaAppl;
    private String resTownPrompt;
    private Integer resTownOrder;
    private String resTownAppl;
    private String regionPrompt;
    private Integer regionOrder;
    private String regionAppl;
    private String postalCodePrompt;
    private Integer postalCodeOrder;
    private String postalCodeAppl;
    private String wsByIpName;
    private String changeWsAtFcy;
    private String addedById;
    private Date addedDate;
    private String displayUserName;
    private String addedAtWsNo;
    private String postalCodeLink;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private byte[] siteLogoLoginScreen;
    private String customerId;
    private String restrictFcyByCurrDb;
    private String enforcePasswordPolicy;
    private String caseSensitivePassword;
    private String allowedSplCharInPassword;
    private Integer passwordLengthMin;
    private Integer passwordLengthMax;
    private String firstLoginChangePassword;
    private String changePasswordMandatory;
    private String gstinSite;
    private String multipleLoginAllowed;
    private Integer unlockUserSessionHrs;
    private String splNurUnitToEnable;
    private String natidMandPractOthstaff;
    private Integer disUserVal;
}
