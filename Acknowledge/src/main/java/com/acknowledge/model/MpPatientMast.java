package com.acknowledge.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Represents the patient entity in the database.
 * <p>
 * The MP_PATIENT_MAST table contains detailed information about patients, including their personal details,
 * identification numbers, contact information, demographic data, and status information.
 * This entity is used to map the data from the table to Java objects.
 * </p>
 */
@Entity
@Table(name = "MP_PATIENT_MAST")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class MpPatientMast {

    @Id
    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "PATIENT_SER_GRP_CODE")
    private String patientSerGrpCode;

    @Column(name = "PATIENT_CAT_CODE")
    private String patientCatCode;

    @Column(name = "OLD_PATIENT_ID")
    private String oldPatientId;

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

    @Column(name = "LAST_NAME_PREFIX")
    private String lastNamePrefix;

    @Column(name = "NAME_SUFFIX")
    private String nameSuffix;

    @Column(name = "SHORT_NAME")
    private String shortName;

    @Column(name = "ARAB_SNDX_FIRST_NAME")
    private String arabSndxFirstName;

    @Column(name = "ARAB_SNDX_SECOND_NAME")
    private String arabSndxSecondName;

    @Column(name = "ARAB_SNDX_THIRD_NAME")
    private String arabSndxThirdName;

    @Column(name = "ARAB_SNDX_LAST_NAME")
    private String arabSndxLastName;

    @Column(name = "ALTERNATE_ID_TYPE")
    private String alternateIdType;

    @Column(name = "ALTERNATE_ID_NUM")
    private String alternateIdNum;

    @Column(name = "ALTERNATE_ID_EXP_DATE")
    private Date alternateIdExpDate;

    @Column(name = "ALTERNATE_ID2_TYPE")
    private String alternateId2Type;

    @Column(name = "ALTERNATE_ID2_NUM")
    private String alternateId2Num;

    @Column(name = "ALTERNATE_ID2_EXP_DATE")
    private Date alternateId2ExpDate;

    @Column(name = "ALTERNATE_ID3_TYPE")
    private String alternateId3Type;

    @Column(name = "ALTERNATE_ID3_NUM")
    private String alternateId3Num;

    @Column(name = "ALTERNATE_ID3_EXP_DATE")
    private Date alternateId3ExpDate;

    @Column(name = "ALTERNATE_ID4_TYPE")
    private String alternateId4Type;

    @Column(name = "ALTERNATE_ID4_NUM")
    private String alternateId4Num;

    @Column(name = "ALTERNATE_ID4_EXP_DATE")
    private Date alternateId4ExpDate;

    @Column(name = "NATIONAL_ID_NUM")
    private String nationalIdNum;

    @Column(name = "DATE_OF_BIRTH")
    private Date dateOfBirth;

    @Column(name = "ACTUAL_DOB_YN")
    private String actualDob;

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

    @Column(name = "SEX")
    private String sex;

    @Column(name = "MAR_STATUS_CODE")
    private String marStatusCode;

    @Column(name = "NATIONALITY_CODE")
    private String nationalityCode;

    @Column(name = "RES_AREA_CODE")
    private String resAreaCode;

    @Column(name = "RES_TEL_NUM")
    private String resTelNum;

    @Column(name = "OTHER_CONTACT_NUM")
    private String otherContactNum;

    @Column(name = "PLACE_OF_BIRTH")
    private String placeOfBirth;

    @Column(name = "OCPN_CODE")
    private String ocpnCode;

    @Column(name = "OCPN_OTHER_DESC")
    private String ocpnOtherDesc;

    @Column(name = "RELIGION_CODE")
    private String religionCode;

    @Column(name = "PATIENT_LANGUAGE")
    private String patientLanguage;

    @Column(name = "PRIMARY_LANGUAGE_ID")
    private String primaryLanguageId;

    @Column(name = "SECT_CODE")
    private String sectCode;

    @Column(name = "LAST_CONTACT_DATE")
    private Date lastContactDate;

    @Column(name = "INHOUSE_BIRTH_YN")
    private String inhouseBirth;

    @Column(name = "RACE_CODE")
    private String raceCode;

    @Column(name = "DECEASED_YN")
    private String deceased;

    @Column(name = "DECEASED_DATE")
    private Date deceasedDate;

    @Column(name = "PROTECTION_IND")
    private String protectionInd;

    @Column(name = "REGN_DATE")
    private Date regnDate;

    @Column(name = "INPATIENT_YN")
    private String inpatient;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "ACTIVE_YN")
    private String active;

    @Column(name = "ENGLISH_SNDX_FIRST_NAME")
    private String englishSndxFirstName;

    @Column(name = "ENGLISH_SNDX_SECOND_NAME")
    private String englishSndxSecondName;

    @Column(name = "ENGLISH_SNDX_THIRD_NAME")
    private String englishSndxThirdName;

    @Column(name = "ENGLISH_SNDX_LAST_NAME")
    private String englishSndxLastName;

    @Column(name = "RES_TOWN_CODE")
    private String resTownCode;

    @Column(name = "CITIZEN_YN")
    private String citizen;

    @Column(name = "CONTACT6_NO")
    private String contact6No;
}