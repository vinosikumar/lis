package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SMMenuHdrLangVw.
 */
@Data
public class SmMenuHdrLangVwDTO {

    private String menuId;
    private String languageId;
    private Integer ordby;
    private String menuName;
    private String rootMenu;
    private String devTool;
    private String respGroupId;
    private String adhocMenu;
    private Date adhocMenuEffFrom;
    private Date adhocMenuEffTo;
    private String remarks;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
}

