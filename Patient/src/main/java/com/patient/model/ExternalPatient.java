package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MP_EXT_PERSON")
public class ExternalPatient {
    @Id
    @Column(name = "PERSON_ID")
    private String personId;

    @Column(name = "PER_SER_GRP_CODE")
    private String perSerGrpCode;

    @Column(name = "REF_SOURCE_CODE")
    private String refSourceCode;

    @Column(name = "SOURCE_LOCATION")
    private String sourceLocation;

    @Column(name = "SOURCE_PER_PREFIX")
    private String sourcePerPrefix;

    @Column(name = "SOURCE_PERSON_ID")
    private String sourcePersonId;

    @Column(name = "PERSON_TYPE")
    private String personType;

    @Column(name = "NATIONAL_ID_NO")
    private String nationalIdNo;

    @Column(name = "ALT_ID1_TYPE")
    private String altId1Type;

    @Column(name = "ALT_ID2_TYPE")
    private String altId2Type;

    @Column(name = "ALT_ID3_TYPE")
    private String altId3Type;

    @Column(name = "ALT_ID4_TYPE")
    private String altId4Type;

    @Column(name = "ALT_ID1_NO")
    private String altId1No;

    @Column(name = "ALT_ID2_NO")
    private String altId2No;

    @Column(name = "ALT_ID3_NO")
    private String altId3No;

    @Column(name = "ALT_ID4_NO")
    private String altId4No;

    @Column(name = "ALT_ID1_EXP_DATE")
    private Date altId1ExpDate;

    @Column(name = "ALT_ID2_EXP_DATE")
    private Date altId2ExpDate;

    @Column(name = "ALT_ID3_EXP_DATE")
    private Date altId3ExpDate;

    @Column(name = "ALT_ID4_EXP_DATE")
    private Date altId4ExpDate;

    @Column(name = "OTH_ALT_ID_TYPE")
    private String othAltIdType;

    @Column(name = "OTH_ALT_ID_NO")
    private String othAltIdNo;

    @Column(name = "CONTACT1_MODE")
    private String contact1Mode;

    @Column(name = "CONTACT1_STATUS")
    private String contact1Status;

    @Column(name = "CONTACT1_NO")
    private String contact1No;

    @Column(name = "CONTACT2_MODE")
    private String contact2Mode;

    @Column(name = "CONTACT2_STATUS")
    private String contact2Status;

    @Column(name = "CONTACT2_NO")
    private String contact2No;

    @Column(name = "CONTACT3_MODE")
    private String contact3Mode;

    @Column(name = "CONTACT3_STATUS")
    private String contact3Status;

    @Column(name = "CONTACT3_NO")
    private String contact3No;

    @Column(name = "CONTACT4_MODE")
    private String contact4Mode;

    @Column(name = "CONTACT4_STATUS")
    private String contact4Status;

    @Column(name = "CONTACT4_NO")
    private String contact4No;

    @Column(name = "CONTACT5_MODE")
    private String contact5Mode;

    @Column(name = "CONTACT5_STATUS")
    private String contact5Status;

    @Column(name = "CONTACT5_NO")
    private String contact5No;

    @Column(name = "EMAIL_ID")
    private String emailId;

    @Column(name = "RES_AREA_CODE")
    private String resAreaCode;

    @Column(name = "REGION_CODE")
    private String regionCode;

    @Column(name = "RES_TOWN_CODE")
    private String resTownCode;

    @Column(name = "RES_TOWN_DESC")
    private String resTownDesc;

    @Column(name = "FAMILY_ORG_ID")
    private String familyOrgId;

    @Column(name = "FAMILY_LINK_NO")
    private String familyLinkNo;

    @Column(name = "RELATIONSHIP_TO_HEAD")
    private String relationshipToHead;

    @Column(name = "NAME_PREFIX")
    private String namePrefix;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "SECOND_NAME")
    private String secondName;

    @Column(name = "THIRD_NAME")
    private String thirdName;

    @Column(name = "FAMILY_NAME_PREFIX")
    private String familyNamePrefix;

    @Column(name = "FAMILY_NAME")
    private String familyName;

    @Column(name = "NAME_SUFFIX")
    private String nameSuffix;

    @Column(name = "PERSON_NAME")
    private String personName;

    @Column(name = "NAME_PREFIX_LOC_LANG")
    private String namePrefixLocLang;

    @Column(name = "FIRST_NAME_LOC_LANG")
    private String firstNameLocLang;

    @Column(name = "SECOND_NAME_LOC_LANG")
    private String secondNameLocLang;

    @Column(name = "THIRD_NAME_LOC_LANG")
    private String thirdNameLocLang;

    @Column(name = "FAMILY_NAME_LOC_LANG")
    private String familyNameLocLang;

    @Column(name = "NAME_SUFFIX_LOC_LANG")
    private String nameSuffixLocLang;

    @Column(name = "PERSON_NAME_LOC_LANG")
    private String personNameLocLang;

    @Column(name = "GENERIC_SNDX_FIRST")
    private String genericSndxFirst;

    @Column(name = "GENERIC_SNDX_SECOND")
    private String genericSndxSecond;

    @Column(name = "GENERIC_SNDX_THIRD")
    private String genericSndxThird;

    @Column(name = "GENERIC_SNDX_FAMILY")
    private String genericSndxFamily;

    @Column(name = "GENERIC_SNDX_FIRST_SECOND")
    private String genericSndxFirstSecond;

    @Column(name = "GENERIC_SNDX_FIRST_FAMILY")
    private String genericSndxFirstFamily;

    @Column(name = "ETHNIC_SNDX_FIRST")
    private String ethnicSndxFirst;

    @Column(name = "ETHNIC_SNDX_SECOND")
    private String ethnicSndxSecond;

    @Column(name = "ETHNIC_SNDX_THIRD")
    private String ethnicSndxThird;

    @Column(name = "ETHNIC_SNDX_FAMILY")
    private String ethnicSndxFamily;

    @Column(name = "ETHNIC_SNDX_FIRST_SECOND")
    private String ethnicSndxFirstSecond;

    @Column(name = "ETHNIC_SNDX_FIRST_FAMILY")
    private String ethnicSndxFirstFamily;

    @Column(name = "SEX")
    private String sex;

    @Column(name = "DATE_OF_BIRTH")
    private Date dateOfBirth;

    @Column(name = "CALCULATED_AGE_YN")
    private String calculatedAgeYn;

    @Column(name = "MAR_STATUS_CODE")
    private String marStatusCode;

    @Column(name = "ALIAS_NAME")
    private String aliasName;

    @Column(name = "MOTHER_MAIDEN_NAME")
    private String motherMaidenName;

    @Column(name = "PUBLICITY_LEVEL")
    private String publicityLevel;

    @Column(name = "PROTECTION_IND")
    private String protectionInd;

    @Column(name = "CODED_PSEUDO_NAME")
    private String codedPseudoName;

    @Column(name = "RACE_CODE")
    private String raceCode;

    @Column(name = "ETHNIC_GRP_CODE")
    private String ethnicGrpCode;

    @Column(name = "RELGN_CODE")
    private String relgnCode;

    @Column(name = "RELGN_SECT_CODE")
    private String relgnSectCode;

    @Column(name = "CITIZEN_YN")
    private String citizenYn;

    @Column(name = "LEGAL_YN")
    private String legalYn;

    @Column(name = "NATIONALITY_CODE")
    private String nationalityCode;

    @Column(name = "BIRTH_PLACE_CODE")
    private String birthPlaceCode;

    @Column(name = "PLACE_OF_BIRTH")
    private String placeOfBirth;

    @Column(name = "PER_CAT_CODE")
    private String perCatCode;

    @Column(name = "PRIMARY_LANGUAGE_ID")
    private String primaryLanguageId;

    @Column(name = "SPL_HANDLING_CODE")
    private String splHandlingCode;

    @Column(name = "REF_PHYSICIAN_ID")
    private String refPhysicianId;

    @Column(name = "PRIMARY_CARE_PHYSICIAN_ID")
    private String primaryCarePhysicianId;

    @Column(name = "PREF_FACILITY_ID")
    private String prefFacilityId;

    @Column(name = "REGN_FACILITY_ID")
    private String regnFacilityId;

    @Column(name = "REGN_DATE")
    private Date regnDate;

    @Column(name = "GENERAL_ALERT")
    private String generalAlert;

    @Column(name = "ACTIVE_YN")
    private String activeYn;

    @Column(name = "INACT_ACT_REASON_CODE")
    private String inactActReasonCode;

    @Column(name = "INACT_ACT_REMARKS")
    private String inactActRemarks;

    @Column(name = "SUSPEND_YN")
    private String suspendYn;

    @Column(name = "STATUS_REASON_CODE")
    private String statusReasonCode;

    @Column(name = "STATUS_REMARKS")
    private String statusRemarks;

    @Column(name = "LAST_CONTACT_DATE")
    private Date lastContactDate;

    @Column(name = "DECEASED_YN")
    private String deceasedYn;

    @Column(name = "DECEASED_DATE")
    private Date deceasedDate;

    @Column(name = "DEATH_STATUS_REMARKS")
    private String deathStatusRemarks;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "PERSON_PHOTO_IN_DB_YN")
    private String personPhotoInDbYn;

    @Column(name = "LANGUAGE_ID")
    private String languageId;
}
