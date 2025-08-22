package com.patient.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_PATIENT_MAST")
public class ReferralPatientMaster {

    @Id
    @Column(name = "PATIENT_ID", nullable = false, unique = true)
    private String patientId;

    @Column(name = "PATIENT_SER_GRP_CODE")
    private String patientSerGrpCode;

    @Column(name = "PATIENT_CAT_CODE")
    private String patientCatCode;

    @Column(name = "REF_SOURCE_CODE")
    private String refSourceCode;

    @Column(name = "REF_CONSULTANT_ID")
    private String refConsultantId;

    @Column(name = "TITLE_CODE")
    private String titleCode;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "SECOND_NAME")
    private String secondName;

    @Column(name = "THIRD_NAME")
    private String thirdName;

    @Column(name = "LAST_NAME")
    private String lastName;

    @Column(name = "SHORT_NAME")
    private String shortName;

    @Column(name = "LOCAL_TITLE_CODE")
    private String localTitleCode;

    @Column(name = "FIRST_NAME_LOC_LANG")
    private String firstNameLocLang;

    @Column(name = "SECOND_NAME_LOC_LANG")
    private String secondNameLocLang;

    @Column(name = "THIRD_NAME_LOC_LANG")
    private String thirdNameLocLang;

    @Column(name = "LAST_NAME_LOC_LANG")
    private String lastNameLocLang;

    @Column(name = "SHORT_NAME_LOC_LANG")
    private String shortNameLocLang;

    @Column(name = "NATIONAL_ID_NUM")
    private String nationalIdNum;

    @Column(name = "SEX")
    private String sex;

    @Column(name = "DATE_OF_BIRTH")
    @Temporal(TemporalType.DATE)
    private Date dateOfBirth;

    @Column(name = "PLACE_OF_BIRTH")
    private String placeOfBirth;

    @Column(name = "NATIONALITY_CODE")
    private String nationalityCode;

    @Column(name = "MAR_STATUS_CODE")
    private String marStatusCode;

    @Column(name = "RELIGION_CODE")
    private String religionCode;

    @Column(name = "PATIENT_LANGUAGE")
    private String patientLanguage;

    @Column(name = "TOWN_CODE")
    private String townCode;

    @Column(name = "TOWN_NAME")
    private String townName;

    @Column(name = "RES_WILAYAT_CODE")
    private String resWilayatCode;

    @Column(name = "REGN_DATE")
    @Temporal(TemporalType.DATE)
    private Date regnDate;

    @Column(name = "DECEASED_YN")
    private String deceasedYn;

    @Column(name = "DECEASED_DATE")
    @Temporal(TemporalType.DATE)
    private Date deceasedDate;

    @Column(name = "SECURITY_LEVEL")
    private String securityLevel;

    @Column(name = "ACTUAL_PATIENT_ID")
    private String actualPatientId;

    @Column(name = "REF_PAT_ID_FILTERED")
    private String refPatIdFiltered;

    @Column(name = "ACTUAL_DOB_YN")
    @Temporal(TemporalType.DATE)
    private Date actualDobYn;

    @Column(name = "RACE_CODE")
    private String raceCode;

    @Column(name = "LOCATION")
    private String location;

    @Column(name = "STATUS")
    private String status;
}