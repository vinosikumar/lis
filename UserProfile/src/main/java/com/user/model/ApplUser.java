package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Entity representing a user in the system.
 * This class maps to the "sm_appl_user" table in the database.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "sm_appl_user")
public class ApplUser {
    @Id
    @Column(name = "APPL_USER_ID")
    private String userId;

    @Column(name = "APPL_USER_NAME")
    private String userName;

    @Column(name = "APPL_USER_PASSWORD")
    private String userPassword;

    @Column(name = "PIN_NO")
    private String pinNo;

    @Column(name = "EFF_DATE_FROM")
    private LocalDate effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private LocalDate effDateTo;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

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
    private String firstLogin;

    @Column(name = "MULTI_FACILITY_ACCESS_YN")
    private String multiFacilityAccess;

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
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "APPL_USER_LONG_NAME")
    private String userLongName;

    @Column(name = "ACTIVE_DIR_ID")
    private String activeDirId;

    @Column(name = "DISABLE_DATE_TIME")
    private Date disableDateTime;

    @Column(name = "ENABLE_DATE_TIME")
    private Date enableDateTime;
    
    @Column(name = "LINK_AD_USER")
    private String linkAdUser;
}