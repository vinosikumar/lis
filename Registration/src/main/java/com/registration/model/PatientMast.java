package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * Entity class for RL_PATIENT_MAST.
 */
@Entity
@Table(name = "RL_PATIENT_MAST")
@Data
public class PatientMast {

    @Id
    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;

    @Column(name = "PATIENT_SER_GRP_CODE", length = 5)
    private String patientSerGrpCode;

    @Column(name = "PATIENT_CAT_CODE", length = 4)
    private String patientCatCode;

    @Column(name = "REF_SOURCE_CODE", length = 6)
    private String refSourceCode;

    @Column(name = "REF_CONSULTANT_ID", length = 6)
    private String refConsultantId;

    @Column(name = "TITLE_CODE", length = 80)
    private String titleCode;

    @Column(name = "FIRST_NAME", length = 80)
    private String firstName;

    @Column(name = "SECOND_NAME", length = 80)
    private String secondName;

    @Column(name = "THIRD_NAME", length = 80)
    private String thirdName;

    @Column(name = "LAST_NAME", length = 80)
    private String lastName;

    @Column(name = "SHORT_NAME", length = 60)
    private String shortName;

    @Column(name = "LOCAL_TITLE_CODE", length = 80)
    private String localTitleCode;

    @Column(name = "FIRST_NAME_LOC_LANG", length = 80)
    private String firstNameLocLang;

    @Column(name = "SECOND_NAME_LOC_LANG", length = 80)
    private String secondNameLocLang;

    @Column(name = "THIRD_NAME_LOC_LANG", length = 80)
    private String thirdNameLocLang;

    @Column(name = "LAST_NAME_LOC_LANG", length = 80)
    private String lastNameLocLang;

    @Column(name = "SHORT_NAME_LOC_LANG", length = 30)
    private String shortNameLocLang;

    @Column(name = "NATIONAL_ID_NUM", length = 20)
    private String nationalIdNum;

    @Column(name = "SEX", length = 1)
    private String sex;

    @Column(name = "DATE_OF_BIRTH")
    private Date dateOfBirth;

    @Column(name = "PLACE_OF_BIRTH", length = 30)
    private String placeOfBirth;


    @Column(name = "NATIONALITY_CODE")
    private String nationalityCode;

    @Column(name = "MAR_STATUS_CODE")
    private String maritalStatusCode;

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
    private Date registrationDate;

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
    private String actualDobYn;

    @Column(name = "RACE_CODE")
    private String raceCode;

    @Column(name = "LOCATION")
    private String location;

    @Column(name = "STATUS")
    private String status;


}

