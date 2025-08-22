package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for `MenuOption`.
 */
@Data
public class MenuOptionDTO {

    private String menuId;
    private Integer optionSequenceNo;
    private Integer srlNo;
    private String optionType;
    private String submenuId;
    private String moduleId;
    private String functionId;
    private String functionParameters;
    private String optionDescriptor;
    private String insertAccess;
    private String updateAccess;
    private String deleteAccess;
    private String printAccess;
    private String queryOnlyAccess;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;

}

