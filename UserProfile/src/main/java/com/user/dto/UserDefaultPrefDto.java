package com.user.dto;

import lombok.Data;

/**
 * Data Transfer Object (DTO) for UserDefaultPref.
 * This class represents the user data to be transferred between client and server.
 */
@Data
public class UserDefaultPrefDto {

    private String userId;
    private String facilityId;
    private String facilityName;
    private String respId;
    private String respName;
    private String languageId;
    private String languageName;
    private String moduleId;
    private String moduleName;
    private String functionId;
}
