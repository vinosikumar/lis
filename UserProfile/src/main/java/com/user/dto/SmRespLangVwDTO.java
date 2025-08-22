package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SM_RESP_LANG_VW.
 */
@Data
public class SmRespLangVwDTO {

    private String respId;
    private String languageId;
    private Integer ordby;
    private String respName;
    private String respGroupId;
    private String menuId;
    private String oraRoleId;
    private String allEntities;
    private String remarks;
    private String devTool;
    private Date effDateFrom;
    private Date effDateTo;
    private String effStatus;
    private String desktopCode;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;

}
