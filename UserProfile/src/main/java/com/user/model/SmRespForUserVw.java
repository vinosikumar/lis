package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing the SM_RESP_FOR_USER_VW table.
 * <p>
 * This entity contains information about application user responsibilities and menus.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_RESP_FOR_USER_VW")
public class SmRespForUserVw {

    @Id
    @Column(name = "APPL_USER_ID", nullable = false)
    private String applUserId;

    @Column(name = "APPL_USER_NAME")
    private String applUserName;

    @Column(name = "RESP_ID")
    private String respId;

    @Column(name = "RESP_NAME")
    private String respName;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "DEV_TOOL")
    private String devTool;

    @Column(name = "ADHOC_MENU_ID")
    private String adhocMenuId;

    @Column(name = "ADHOC_MENU_NAME")
    private String adhocMenuName;

    @Column(name = "ADHOC_MENU_EFF_FROM")
    private Date adhocMenuEffFrom;

    @Column(name = "ADHOC_MENU_EFF_TO")
    private Date adhocMenuEffTo;

    @Column(name = "REMARKS")
    private String remarks;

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

}

