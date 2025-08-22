package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SM_RESP_FOR_USER_VW.
 * <p>
 * This DTO is used to transfer data between layers for SM_RESP_FOR_USER_VW.
 * </p>
 */
@Data
public class SmRespForUserVwDTO {

    private String applUserId;
    private String applUserName;
    private String respId;
    private String respName;
    private Date effDateFrom;
    private Date effDateTo;
    private String devTool;
    private String adhocMenuId;
    private String adhocMenuName;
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

