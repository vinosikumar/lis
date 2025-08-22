package com.patient.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object (DTO) for the DR_DUP_PATIENT_MAST entity.
 * Used to transfer data between service and controller layers.
 */
@Data
public class DuplicatePatientDTO {

    private Long id;
    private String duplicatePatientId;
    private String correctPatientId;
    private Date replacementDate;
    private String patientSerGrpCode;
    private String patientCatCode;
    private String oldPatientId;
    private String titleCode;
    private String firstName;
    private String secondName;
    private String thirdName;
    private String lastName;
    private String shortName;
    private String arabSndxFirstName;
    private String arabSndxSecondName;
    private String arabSndxThirdName;
    private String arabSndxLastName;
    private String alternateIdType;
    private String alternateIdNum;
    private Date alternateIdExpDate;
    private String alternateId2Type;
    private String alternateId2Num;
    private Date alternateId2ExpDate;
    private String alternateId3Type;
    private String alternateId3Num;
    private Date alternateId3ExpDate;
    private String alternateId4Type;
    private String alternateId4Num;
    private Date alternateId4ExpDate;
    private String nationalIdNum;
    private Date dateOfBirth;
    private String localTitleCode;
    private String firstNameLocLang;
    private String secondNameLocLang;
    private String thirdNameLocLang;
    private String lastNameLocLang;
    private String shortNameLocLang;
    private String sex;
    private String marStatusCode;
    private String nationalityCode;
    private String resAreaCode;
    private String resTelNum;
    private String otherContactNum;
    private String placeOfBirth;
    private String ocpnCode;
    private String ocpnOtherDesc;
    private String religionCode;
    private String patientLanguage;
    private String sectCode;
    private Date lastContactDate;
    private String inhouseBirth;
    private String deceased;
    private Date deceasedDate;
    private String securityLevel;
    private Date regnDate;
    private String addedById;
    private Date addedDate;
    private String modifiedById;
    private Date modifiedDate;
    private String status;
}

