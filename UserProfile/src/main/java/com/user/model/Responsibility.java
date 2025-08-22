package com.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing Responsibility details.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "SM_RESP_HIS_VW")
public class Responsibility {

    @Id
    @Column(name = "RESP_ID", nullable = false, length = 20)
    private String respId;

    @Column(name = "RESP_NAME", length = 30)
    private String respName;

    @Column(name = "EFF_DATE_FROM")
    @Temporal(TemporalType.DATE)
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    @Temporal(TemporalType.DATE)
    private Date effDateTo;

    @Column(name = "RESP_GROUP_ID", length = 4)
    private String respGroupId;

    @Column(name = "RESP_GROUP_NAME", length = 30)
    private String respGroupName;

    @Column(name = "MENU_ID", length = 30)
    private String menuId;

    @Column(name = "MENU_NAME", length = 60)
    private String menuName;

    @Column(name = "ORA_ROLE_ID", length = 20)
    private String oraRoleId;

    @Column(name = "ALL_ENTITIES_YN", length = 1)
    private String allEntities;

    @Column(name = "REMARKS", length = 200)
    private String remarks;

    @Column(name = "EFF_STATUS", length = 1)
    private String effStatus;

    @Column(name = "ADDED_BY_ID", length = 30)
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

