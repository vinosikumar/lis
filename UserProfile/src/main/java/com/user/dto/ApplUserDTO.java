package com.user.dto;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Data Transfer Object (DTO) for ApplUser.
 * This class represents the user data to be transferred between client and server.
 */
@Data
public class ApplUserDTO {

    private String userId;
    private String userName;
    private String userPassword;
    private String pinNo;
    private LocalDate effDateFrom;
    private LocalDate effDateTo;
    private String languageId;
    private String funcRole;
    private String funcRoleId;
    private String contactTelNo;
    private String contactFaxNo;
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
    private Instant addedDate;
    private Instant modifiedDate;
    private Instant disableDateTime;
    private Instant enableDateTime;
    private Instant loginDate;
    private Instant logoutDate;

}