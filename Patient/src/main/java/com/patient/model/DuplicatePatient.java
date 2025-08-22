package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the DR_DUP_PATIENT_MAST table.
 */
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "DR_DUP_PATIENT_MAST")
public class DuplicatePatient {

    @Id
    @Column(name = "DUPLICATE_PATIENT_ID")
    private String duplicatePatientId;

    @Column(name = "CORRECT_PATIENT_ID")
    private String correctPatientId;

    @Column(name = "REPLACEMENT_DATE")
    private Date replacementDate;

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

    @Column(name = "SECT_CODE")
    private String sectCode;

    @Column(name = "LAST_CONTACT_DATE")
    private Date lastContactDate;

    @Column(name = "INHOUSE_BIRTH_YN")
    private String inhouseBirth;

    @Column(name = "DECEASED_YN")
    private String deceased;

    @Column(name = "DECEASED_DATE")
    private Date deceasedDate;

    @Column(name = "SECURITY_LEVEL")
    private String securityLevel;

    @Column(name = "REGN_DATE")
    private Date regnDate;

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

}
