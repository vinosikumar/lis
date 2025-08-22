package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_APPL_USER_LANG_VW")
public class SmApplUserLangVw {
    @Id
    @Column(name = "APPL_USER_ID")
    private String applUserId;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordBy;

    @Column(name = "APPL_USER_NAME")
    private String applUserName;

    @Column(name = "APPL_USER_PASSWORD")
    private String applUserPassword;

    @Column(name = "PIN_NO")
    private String pinNo;

    @Column(name = "EFF_DATE_FROM")
    private LocalDateTime effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private LocalDateTime effDateTo;

    @Column(name = "FUNC_ROLE")
    private String funcRole;

    @Column(name = "FUNC_ROLE_ID")
    private String funcRoleId;

    @Column(name = "ORA_RSRC_GROUP_ID")
    private String oraRsrcGroupId;

    @Column(name = "RESP_GROUP_ID")
    private String respGroupId;

    @Column(name = "REP_FACILITY_ID")
    private String repFacilityId;

    @Column(name = "CONTACT_TEL_NO")
    private String contactTelNo;

    @Column(name = "CONTACT_FAX_NO")
    private String contactFaxNo;

    @Column(name = "RES_TEL_NO")
    private String resTelNo;

    @Column(name = "MOBILE_TEL_NO")
    private String mobileTelNo;

    @Column(name = "EMAIL_ID")
    private String emailId;

    @Column(name = "WS_NO")
    private String wsNo;

    @Column(name = "FIRST_LOGIN_YN")
    private String firstLoginYn;

    @Column(name = "MULTI_FACILITY_ACCESS_YN")
    private String multiFacilityAccessYn;

    @Column(name = "REPORTS_HOME_DIR")
    private String reportsHomeDir;

    @Column(name = "EMPLOYEE_NO")
    private String employeeNo;

    @Column(name = "REMARKS")
    private String remarks;

    @Column(name = "PREFERRED_STYLE")
    private String preferredStyle;

    @Column(name = "EFF_STATUS")
    private String effStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;
}