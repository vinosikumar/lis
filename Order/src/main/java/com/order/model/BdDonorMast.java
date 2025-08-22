package com.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "BD_DONOR_MAST")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BdDonorMast {

    @Id
    @Column(name = "DONOR_ID", nullable = false, length = 60)
    private String donorId;

    @Column(name = "ACT_PATIENT_ID", nullable = false, length = 60)
    private String actPatientId;

    @Column(name = "PATIENT_SER_GRP_CODE", nullable = false, length = 15)
    private String patientSerGrpCode;

    @Column(name = "PATIENT_CAT_CODE", length = 12)
    private String patientCatCode;

    @Column(name = "REF_SOURCE_CODE", nullable = false, length = 18)
    private String refSourceCode;

    @Column(name = "TITLE_CODE", length = 240)
    private String titleCode;

    @Column(name = "PATIENT_ID", nullable = false, length = 60)
    private String patientId;

    @Column(name = "ACTUAL_PATIENT_ID", length = 54)
    private String actualPatientId;

    @Column(name = "FIRST_NAME", length = 240)
    private String firstName;

    @Column(name = "SECOND_NAME", length = 240)
    private String secondName;

    @Column(name = "THIRD_NAME", length = 240)
    private String thirdName;

    @Column(name = "LAST_NAME", length = 240)
    private String lastName;

    @Column(name = "DONOR_NAME", length = 240)
    private String donorName;

    @Column(name = "LOCAL_TITLE_CODE", length = 240)
    private String localTitleCode;

    @Column(name = "FIRST_NAME_LOC_LANG", length = 240)
    private String firstNameLocLang;

    @Column(name = "SECOND_NAME_LOC_LANG", length = 240)
    private String secondNameLocLang;

    @Column(name = "THIRD_NAME_LOC_LANG", length = 240)
    private String thirdNameLocLang;

    @Column(name = "LAST_NAME_LOC_LANG", length = 240)
    private String lastNameLocLang;

    @Column(name = "DONOR_NAME_LOC_LANG", length = 240)
    private String donorNameLocLang;

    @Column(name = "ADDR1_LINE1", length = 300)
    private String addr1Line1;

    @Column(name = "ADDR1_LINE2", length = 300)
    private String addr1Line2;

    @Column(name = "ADDR1_LINE3", length = 300)
    private String addr1Line3;

    @Column(name = "ADDR1_LINE4", length = 24)
    private String addr1Line4;

    @Column(name = "ADDR1_LINE5", length = 90)
    private String addr1Line5;

    @Column(name = "ADDR1_LINE6", length = 300)
    private String addr1Line6;

    @Column(name = "ADDR1_LINE7", length = 300)
    private String addr1Line7;

    @Column(name = "ADDR1_LINE8", length = 300)
    private String addr1Line8;

    @Column(name = "ADDR1_LINE9", length = 24)
    private String addr1Line9;

    @Column(name = "ADDR1_LINE10", length = 18)
    private String addr1Line10;

    @Column(name = "ADDR1_LINE11", length = 18)
    private String addr1Line11;

    @Column(name = "RES_AREA_CODE", length = 18)
    private String resAreaCode;

    @Column(name = "RES_TOWN_CODE", length = 18)
    private String resTownCode;

    @Column(name = "NATIONALITY_CODE", length = 12)
    private String nationalityCode;

    @Column(name = "PRIMARY_RES_TEL_NUM", length = 60)
    private String primaryResTelNum;

    @Column(name = "OTHER_RES_TEL_NUM", length = 60)
    private String otherResTelNum;

    @Column(name = "E_MAIL_ADDRESS", length = 150)
    private String emailAddress;

    @Column(name = "DFLT_SNDX_TYPE", length = 3)
    private String dfltSndxType;

    @Column(name = "DATE_OF_BIRTH")
    private Date dateOfBirth;

    @Column(name = "ACTUAL_DOB_YN", length = 3)
    private String actualDobYn;

    @Column(name = "SEX", nullable = false, length = 3)
    private String sex;

    @Column(name = "ACTIVE_YN", nullable = false, length = 3)
    private String activeYn;

    @Column(name = "SUSPEND_YN", nullable = false, length = 3)
    private String suspendYn;

    @Column(name = "DECEASED_YN", nullable = false, length = 3)
    private String deceasedYn;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 90)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 90)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "REGN_FACILITY_ID", nullable = false, length = 6)
    private String regnFacilityId;
}
