package com.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing the menu option.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_MENU_DTl")
public class MenuOption {

    @Id
    @Column(name = "MENU_ID", nullable = false, length = 30)
    private String menuId;

    @Column(name = "OPTION_SEQUENCE_NO", nullable = false)
    private Long optionSequenceNo;

    @Column(name = "SRL_NO", nullable = false)
    private Long srlNo;

    @Column(name = "OPTION_TYPE", length = 1)
    private String optionType;

    @Column(name = "SUBMENU_ID", length = 30)
    private String submenuId;

    @Column(name = "MODULE_ID", length = 2)
    private String moduleId;

    @Column(name = "FUNCTION_ID", length = 30)
    private String functionId;

    @Column(name = "FUNCTION_PARAMETERS", length = 2000)
    private String functionParameters;

    @Column(name = "OPTION_DESCRIPTOR", length = 60)
    private String optionDescriptor;

    @Column(name = "INSERT_ACCESS_YN", length = 1)
    private String insertAccess;

    @Column(name = "UPDATE_ACCESS_YN", length = 1)
    private String updateAccess;

    @Column(name = "DELETE_ACCESS_YN", length = 1)
    private String deleteAccess;

    @Column(name = "PRINT_ACCESS_YN", length = 1)
    private String printAccess;

    @Column(name = "QUERY_ONLY_ACCESS_YN", length = 1)
    private String queryOnlyAccess;

    @Column(name = "ADDED_BY_ID", length = 3)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

}

