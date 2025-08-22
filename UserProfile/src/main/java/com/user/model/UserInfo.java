package com.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "SY_USER_LANG_VW")
public class UserInfo {

    @Id
    @Column(name = "USER_ID", length = 30, nullable = false)
    private String userId;

    @Column(name = "FACILITY_ID", length = 2, nullable = false)
    private String facilityId;

    @Column(name = "USERNAME", length = 60, nullable = false)
    private String username;

    @Column(name = "PASSWORD", length = 64, nullable = false)
    private String password;

    @Column(name = "PIN_NO", length = 64)
    private String pinNo;

    @Column(name = "FUNC_ROLE", length = 1)
    private String funcRole;

    @Column(name = "FUNC_ROLE_ID", length = 20)
    private String funcRoleId;

    @Column(name = "EFF_DATE_FROM")
    @Temporal(TemporalType.DATE)
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    @Temporal(TemporalType.DATE)
    private Date effDateTo;

    @Column(name = "DEPT_CODE", length = 1)
    private String deptCode;

    @Column(name = "SECT_CODE", length = 1)
    private String sectCode;

    @Column(name = "PC_ID", length = 30)
    private String pcId;

    @Column(name = "CONTACT_NUM", length = 20)
    private String contactNum;

    @Column(name = "REMARKS", length = 200)
    private String remarks;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "STATUS", length = 1)
    private String status;
}
