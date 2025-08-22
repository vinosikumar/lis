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
 * Entity representing the SM_MENU_DTL table.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SM_MENU_DTL")
public class SmMenuDtl {

    @Id
    @Column(name = "MENU_ID", nullable = false)
    private String menuId;

    @Column(name = "OPTION_SEQUENCE_NO")
    private Integer optionSequenceNo;

    @Column(name = "SRL_NO")
    private Integer srlNo;

    @Column(name = "OPTION_TYPE")
    private String optionType;

    @Column(name = "SUBMENU_ID")
    private String submenuId;

    @Column(name = "MODULE_ID")
    private String moduleId;

    @Column(name = "FUNCTION_ID")
    private String functionId;

    @Column(name = "FUNCTION_PARAMETERS")
    private String functionParameters;

    @Column(name = "OPTION_DESCRIPTOR")
    private String optionDescriptor;

    @Column(name = "INSERT_ACCESS_YN")
    private String insertAccess;

    @Column(name = "UPDATE_ACCESS_YN")
    private String updateAccess;

    @Column(name = "DELETE_ACCESS_YN")
    private String deleteAccess;

    @Column(name = "PRINT_ACCESS_YN")
    private String printAccess;

    @Column(name = "QUERY_ONLY_ACCESS_YN")
    private String queryOnlyAccess;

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
