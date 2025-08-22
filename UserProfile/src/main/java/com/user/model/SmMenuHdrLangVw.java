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
 * Entity representing the SM_MENU_HDR_LANG_VW table.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SM_MENU_HDR_LANG_VW")
public class SmMenuHdrLangVw {

    @Id
    @Column(name = "MENU_ID", nullable = false)
    private String menuId;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordby;

    @Column(name = "MENU_NAME")
    private String menuName;

    @Column(name = "ROOT_MENU_YN")
    private String rootMenu;

    @Column(name = "DEV_TOOL")
    private String devTool;

    @Column(name = "RESP_GROUP_ID")
    private String respGroupId;

    @Column(name = "ADHOC_MENU_YN")
    private String adhocMenu;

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
