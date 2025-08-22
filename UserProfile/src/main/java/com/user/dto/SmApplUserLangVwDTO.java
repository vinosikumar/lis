package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SM_APPL_USER_LANG_VW.
 */
@Data
public class SmApplUserLangVwDTO {

    private String applUserId;
    private String languageId;
    private Integer ordby;
    private String applUserName;
    private String applUserPassword;
    private String pinNo;
    private Date effDateFrom;
    private Date effDateTo;
    private String funcRole;
    private String funcRoleId;
    private String oraRsrcGroupId;
    private String respGroupId;
    private String repFacilityId;
    private String contactTelNo;
    private String contactFaxNo;
    private String resTelNo;
    private String mobileTelNo;
    private String emailId;
    private String wsNo;
    private String firstLogin;
    private String multiFacilityAccess;
    private String reportsHomeDir;
    private String employeeNo;
    private String remarks;
    private String preferredStyle;
    private String effStatus;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;

}
