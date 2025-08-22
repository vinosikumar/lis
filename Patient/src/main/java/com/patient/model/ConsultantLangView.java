package com.patient.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "RL_CONSULTANTS_LANG_VW")
@Data
public class ConsultantLangView {

    @Id
    @Column(name = "REF_CONSULTANT_ID", length = 15)
    private String refConsultantId;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "ORDBY", precision = 4, scale = 0)
    private Integer orderBy;

    @Column(name = "LONG_NAME", length = 100)
    private String longName;

    @Column(name = "SHORT_NAME", length = 100)
    private String shortName;

    @Column(name = "ADDRESS_1", length = 30)
    private String address1;

    @Column(name = "ADDRESS_2", length = 30)
    private String address2;

    @Column(name = "ADDRESS_3", length = 30)
    private String address3;

    @Column(name = "TEL_NUM", length = 18)
    private String telNum;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDate addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDate modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 2)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 2)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "LAB_PRACT_CATEGORY", length = 1)
    private String labPractCategory;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "REF_SOURCE_CODE", length = 2)
    private String refSourceCode;

}

