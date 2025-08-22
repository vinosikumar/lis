package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SM_RESP_HIS_VW entity.
 */
@Data
public class SmRespHisVwDTO {

    private String respId;
    private String respName;
    private Date effDateFrom;
    private Date effDateTo;
    private String respGroupId;
    private String respGroupName;
    private String menuId;
    private String menuName;
    private String oraRoleId;
    private String allEntities;
    private String remarks;
    private String effStatus;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;

}

