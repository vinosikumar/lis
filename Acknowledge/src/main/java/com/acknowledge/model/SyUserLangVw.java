package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SY_USER_LANG_VW")
public class SyUserLangVw {
    @Id
    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "USERNAME")
    private String username;

    @Column(name = "PASSWORD")
    private String password;

    @Column(name = "PIN_NO")
    private String pinNo;

    @Column(name = "FUNC_ROLE")
    private String funcRole;

    @Column(name = "FUNC_ROLE_ID")
    private String funcRoleId;

    @Column(name = "EFF_DATE_FROM")
    private LocalDateTime effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private LocalDateTime effDateTo;

    @Column(name = "DEPT_CODE")
    private String deptCode;

    @Column(name = "SECT_CODE")
    private String sectCode;

    @Column(name = "PC_ID")
    private String pcId;

    @Column(name = "CONTACT_NUM")
    private String contactNum;

    @Column(name = "REMARKS")
    private String remarks;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordBy;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "STATUS")
    private String status;
}