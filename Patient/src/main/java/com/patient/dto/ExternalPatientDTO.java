package com.patient.dto;

import java.sql.Date;
import java.time.LocalDateTime;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExternalPatientDTO {
    private String personId;
    private String perSerGrpCode;
    private String refSourceCode;
    private String sourceLocation;
    private String sourcePerPrefix;
    private String sourcePersonId;
    private String personType;
    private String nationalIdNo;
    private String altId1Type;
    private String altId1No;
    private Date altId1ExpDate;
    private String altId2Type;
    private String altId2No;
    private Date altId2ExpDate;
    private String altId3Type;
    private String altId3No;
    private Date altId3ExpDate;
    private String altId4Type;
    private String altId4No;
    private Date altId4ExpDate;
    private String othAltIdType;
    private String othAltIdNo;
    private String contact1Mode;
    private String contact1Status;
    private String contact1No;
    private String contact2Mode;
    private String contact2Status;
    private String contact2No;
    private String contact3Mode;
    private String contact3Status;
    private String contact3No;
    private String contact4Mode;
    private String contact4Status;
    private String contact4No;
    private String contact5Mode;
    private String contact5Status;
    private String contact5No;
    private String emailId;
    private String resAreaCode;
    private String regionCode;
    private String resTownCode;
    private String resTownDesc;
    private String familyOrgId;
    private String familyLinkNo;
    private String relationshipToHead;
    private String namePrefix;
    private String firstName;
    private String secondName;
    private String thirdName;
    private String familyNamePrefix;
    private String familyName;
    private String nameSuffix;
    private String personName;
    private String namePrefixLocLang;
    private String firstNameLocLang;
    private String secondNameLocLang;
    private String thirdNameLocLang;
    private String familyNameLocLang;
    private String nameSuffixLocLang;
    private String personNameLocLang;
    private String genericSndxFirst;
    private String genericSndxSecond;
    private String genericSndxThird;
    private String genericSndxFamily;
    private String genericSndxFirstSecond;
    private String genericSndxFirstFamily;
    private String ethnicSndxFirst;
    private String ethnicSndxSecond;
    private String ethnicSndxThird;
    private String ethnicSndxFamily;
    private String ethnicSndxFirstSecond;
    private String ethnicSndxFirstFamily;
    private String sex;
    private Date dateOfBirth;
    private String calculatedAgeYn;
    private String marStatusCode;
    private String aliasName;
    private String motherMaidenName;
    private String publicityLevel;
    private String protectionInd;
    private String codedPseudoName;
    private String raceCode;
    private String ethnicGrpCode;
    private String relgnCode;
    private String relgnSectCode;
    private String citizenYn;
    private String legalYn;
    private String nationalityCode;
    private String birthPlaceCode;
    private String placeOfBirth;
    private String perCatCode;
    private String primaryLanguageId;
    private String splHandlingCode;
    private String refPhysicianId;
    private String primaryCarePhysicianId;
    private String prefFacilityId;
    private String regnFacilityId;
    private LocalDateTime regnDate;
    private String generalAlert;
    private String activeYn;
    private String inactActReasonCode;
    private String inactActRemarks;
    private String suspendYn;
    private String statusReasonCode;
    private String statusRemarks;
    private LocalDateTime lastContactDate;
    private String deceasedYn;
    private LocalDateTime deceasedDate;
    private String deathStatusRemarks;
    private String addedById;
    private LocalDateTime addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private LocalDateTime modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String personPhotoInDbYn;
    private String languageId;

    public ExternalPatientDTO() {

    }

}
