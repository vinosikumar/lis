package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "SY_PHYSICIAN_MAST_LANG_VW")
@Data
public class ConsultantDescription {

    @Id
    @Column(name = "PHYSICIAN_ID", length = 15, nullable = false)
    private String physicianId;

    @Column(name = "FACILITY_ID", length = 2, nullable = false)
    private String facilityId;

    @Column(name = "PRACT_TYPE", length = 2)
    private String practType;

    @Column(name = "LANGUAGE_ID", length = 2)
    private String languageId;

    @Column(name = "FULL_NAME", length = 30)
    private String fullName;

    @Column(name = "SHORT_NAME", length = 40)
    private String shortName;

    @Column(name = "SHORT_NAME_LOC_LANG", length = 40)
    private String shortNameLocLang;

    @Column(name = "LONG_NAME", length = 100)
    private String longName;

    @Column(name = "SEX", length = 1)
    private String sex;

    @Column(name = "HKID_NO", length = 15)
    private String hkidNo;

    @Column(name = "DATE_JOINED")
    private LocalDate dateJoined;

    @Column(name = "DATE_OF_BIRTH")
    private LocalDate dateOfBirth;

    @Column(name = "SPLTY_CODE", length = 2)
    private String spltyCode;

    @Column(name = "PHYS_CAT_CODE", length = 1)
    private String physCatCode;

    @Column(name = "CREDENTIALS", length = 30)
    private String credentials;

    @Column(name = "LN1_RES_ADD", length = 30)
    private String ln1ResAdd;

    @Column(name = "LN2_RES_ADD", length = 30)
    private String ln2ResAdd;

    @Column(name = "LN3_RES_ADD", length = 30)
    private String ln3ResAdd;

    @Column(name = "LN4_RES_ADD", length = 30)
    private String ln4ResAdd;

    @Column(name = "RES_TEL_NUM", length = 18)
    private String resTelNum;

    @Column(name = "LN1_OFF_ADD1", length = 30)
    private String ln1OffAdd1;

    @Column(name = "LN2_OFF_ADD1", length = 30)
    private String ln2OffAdd1;

    @Column(name = "LN3_OFF_ADD1", length = 30)
    private String ln3OffAdd1;

    @Column(name = "LN4_OFF_ADD1", length = 30)
    private String ln4OffAdd1;

    @Column(name = "OFF_TEL_NUM1", length = 18)
    private String offTelNum1;

    @Column(name = "LN1_OFF_ADD2", length = 30)
    private String ln1OffAdd2;

    @Column(name = "LN2_OFF_ADD2", length = 30)
    private String ln2OffAdd2;

    @Column(name = "LN3_OFF_ADD2", length = 30)
    private String ln3OffAdd2;

    @Column(name = "LN4_OFF_ADD2", length = 30)
    private String ln4OffAdd2;

    @Column(name = "OFF_TEL_NUM2", length = 18)
    private String offTelNum2;

    @Column(name = "PAGER_NUM", length = 18)
    private String pagerNum;

    @Column(name = "MOBILE_NO", length = 18)
    private String mobileNo;

    @Column(name = "FAX_NO", length = 18)
    private String faxNo;

    @Column(name = "USER_ID", length = 30)
    private String userId;

    @Column(name = "EMAIL_ID", length = 50)
    private String emailId;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDate addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDate modifiedDate;

    @Column(name = "STATUS", length = 1)
    private String status;
}
