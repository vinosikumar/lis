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
 * Entity representing the SM_RESP_HIS_VW table.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SM_RESP_HIS_VW")
public class SmRespHisVw {

    @Id
    @Column(name = "RESP_ID", nullable = false)
    private String respId;

    @Column(name = "RESP_NAME")
    private String respName;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "RESP_GROUP_ID")
    private String respGroupId;

    @Column(name = "RESP_GROUP_NAME")
    private String respGroupName;

    @Column(name = "MENU_ID")
    private String menuId;

    @Column(name = "MENU_NAME")
    private String menuName;

    @Column(name = "ORA_ROLE_ID")
    private String oraRoleId;

    @Column(name = "ALL_ENTITIES_YN")
    private String allEntities;

    @Column(name = "REMARKS")
    private String remarks;

    @Column(name = "EFF_STATUS")
    private String effStatus;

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
