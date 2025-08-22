package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Entity representing the MP_EXT_PER_REL_CONTACTS table with all fields.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MP_EXT_PER_REL_CONTACTS")
public class PersonContact {

    @Id
    @Column(name = "PERSON_ID")
    private String personId;

    @Column(name = "CONTACT1_ROLE")
    private String contact1Role;

    @Column(name = "CONTACT1_RELATION")
    private String contact1Relation;

    @Column(name = "CONTACT1_NAME")
    private String contact1Name;

    @Column(name = "CONTACT1_BIRTH_DATE")
    private Date contact1BirthDate;

    @Column(name = "CONTACT1_NAT_ID_NO")
    private String contact1NatIdNo;

    @Column(name = "CONTACT1_ALT_ID1_TYPE")
    private String contact1AltId1Type;

    @Column(name = "CONTACT1_ALT_ID1_NO")
    private String contact1AltId1No;

    @Column(name = "CONTACT1_ALT_ID2_TYPE")
    private String contact1AltId2Type;

    @Column(name = "CONTACT1_ALT_ID2_NO")
    private String contact1AltId2No;

    @Column(name = "CONTACT1_ALT_ID3_TYPE")
    private String contact1AltId3Type;

    @Column(name = "CONTACT1_ALT_ID3_NO")
    private String contact1AltId3No;

    @Column(name = "CONTACT1_ALT_ID4_TYPE")
    private String contact1AltId4Type;

    @Column(name = "CONTACT1_ALT_ID4_NO")
    private String contact1AltId4No;

    @Column(name = "CONTACT1_OTH_ALT_ID_TYPE")
    private String contact1OthAltIdType;

    @Column(name = "CONTACT1_OTH_ALT_ID_NO")
    private String contact1OthAltIdNo;

    @Column(name = "JOB1_TITLE")
    private String job1Title;

    @Column(name = "ADDR1_LINE1")
    private String addr1Line1;

    @Column(name = "ADDR1_LINE2")
    private String addr1Line2;

    @Column(name = "ADDR1_LINE3")
    private String addr1Line3;

    @Column(name = "ADDR1_LINE4")
    private String addr1Line4;

    @Column(name = "POSTAL1_CODE")
    private String postal1Code;

    @Column(name = "CONTACT1_RES_TOWN_CODE")
    private String contact1ResTownCode;

    @Column(name = "CONTACT1_RES_AREA_CODE")
    private String contact1ResAreaCode;

    @Column(name = "CONTACT1_RES_REGION_CODE")
    private String contact1ResRegionCode;

    @Column(name = "COUNTRY1_CODE")
    private String country1Code;

    @Column(name = "RES1_TEL_NO")
    private String res1TelNo;

    @Column(name = "OFF1_TEL_NO")
    private String off1TelNo;

    @Column(name = "CONTACT1_MOB_TEL_NO")
    private String contact1MobTelNo;

    @Column(name = "CONTACT1_EMAIL_ID")
    private String contact1EmailId;

    @Column(name = "CONTACT2_ROLE")
    private String contact2Role;

    @Column(name = "CONTACT2_RELATION")
    private String contact2Relation;

    @Column(name = "CONTACT2_NAME")
    private String contact2Name;

    @Column(name = "CONTACT2_NAT_ID_NO")
    private String contact2NatIdNo;

    @Column(name = "CONTACT2_OTH_ALT_ID_TYPE")
    private String contact2OthAltIdType;

    @Column(name = "CONTACT2_OTH_ALT_ID_NO")
    private String contact2OthAltIdNo;

    @Column(name = "JOB2_TITLE")
    private String job2Title;

    @Column(name = "ORGANIZATION_NAME")
    private String organizationName;

    @Column(name = "ADDR2_LINE1")
    private String addr2Line1;

    @Column(name = "ADDR2_LINE2")
    private String addr2Line2;

    @Column(name = "ADDR2_LINE3")
    private String addr2Line3;

    @Column(name = "ADDR2_LINE4")
    private String addr2Line4;

    @Column(name = "POSTAL2_CODE")
    private String postal2Code;

    @Column(name = "CONTACT2_RES_TOWN_CODE")
    private String contact2ResTownCode;

    @Column(name = "CONTACT2_RES_AREA_CODE")
    private String contact2ResAreaCode;

    @Column(name = "CONTACT2_RES_REGION_CODE")
    private String contact2ResRegionCode;

    @Column(name = "COUNTRY2_CODE")
    private String country2Code;

    @Column(name = "RES2_TEL_NO")
    private String res2TelNo;

    @Column(name = "OFF2_TEL_NO")
    private String off2TelNo;

    @Column(name = "CONTACT2_MOB_TEL_NO")
    private String contact2MobTelNo;

    @Column(name = "CONTACT2_EMAIL_ID")
    private String contact2EmailId;

    @Column(name = "CONTACT3_ROLE")
    private String contact3Role;

    @Column(name = "CONTACT3_RELATION")
    private String contact3Relation;

    @Column(name = "CONTACT3_NAME")
    private String contact3Name;

    @Column(name = "CONTACT3_NAT_ID_NO")
    private String contact3NatIdNo;

    @Column(name = "CONTACT3_OTH_ALT_ID_TYPE")
    private String contact3OthAltIdType;

    @Column(name = "CONTACT3_OTH_ALT_ID_NO")
    private String contact3OthAltIdNo;

    @Column(name = "JOB3_TITLE")
    private String job3Title;

    @Column(name = "ADDR3_LINE1")
    private String addr3Line1;

    @Column(name = "ADDR3_LINE2")
    private String addr3Line2;

    @Column(name = "ADDR3_LINE3")
    private String addr3Line3;

    @Column(name = "ADDR3_LINE4")
    private String addr3Line4;

    @Column(name = "POSTAL3_CODE")
    private String postal3Code;

    @Column(name = "CONTACT3_RES_TOWN_CODE")
    private String contact3ResTownCode;

    @Column(name = "CONTACT3_RES_AREA_CODE")
    private String contact3ResAreaCode;

    @Column(name = "CONTACT3_RES_REGION_CODE")
    private String contact3ResRegionCode;

    @Column(name = "COUNTRY3_CODE")
    private String country3Code;

    @Column(name = "RES3_TEL_NO")
    private String res3TelNo;

    @Column(name = "OFF3_TEL_NO")
    private String off3TelNo;

    @Column(name = "CONTACT4_ROLE")
    private String contact4Role;

    @Column(name = "CONTACT4_RELATION")
    private String contact4Relation;

    @Column(name = "CONTACT4_NAME")
    private String contact4Name;

    @Column(name = "JOB4_TITLE")
    private String job4Title;

    @Column(name = "ADDR4_LINE1")
    private String addr4Line1;

    @Column(name = "ADDR4_LINE2")
    private String addr4Line2;

    @Column(name = "ADDR4_LINE3")
    private String addr4Line3;

    @Column(name = "ADDR4_LINE4")
    private String addr4Line4;

    @Column(name = "POSTAL4_CODE")
    private String postal4Code;

    @Column(name = "COUNTRY4_CODE")
    private String country4Code;

    @Column(name = "RES4_TEL_NO")
    private String res4TelNo;

    @Column(name = "OFF4_TEL_NO")
    private String off4TelNo;

    @Column(name = "CONTACT5_ROLE")
    private String contact5Role;

    @Column(name = "CONTACT5_RELATION")
    private String contact5Relation;

    @Column(name = "CONTACT5_NAME")
    private String contact5Name;

    @Column(name = "JOB5_TITLE")
    private String job5Title;

    @Column(name = "ADDR5_LINE1")
    private String addr5Line1;

    @Column(name = "ADDR5_LINE2")
    private String addr5Line2;

    @Column(name = "ADDR5_LINE3")
    private String addr5Line3;

    @Column(name = "ADDR5_LINE4")
    private String addr5Line4;

    @Column(name = "POSTAL5_CODE")
    private String postal5Code;

    @Column(name = "COUNTRY5_CODE")
    private String country5Code;

    @Column(name = "RES5_TEL_NO")
    private String res5TelNo;

    @Column(name = "OFF5_TEL_NO")
    private String off5TelNo;

    @Column(name = "OFF_FAX_NO")
    private String offFaxNo;

    @Column(name = "OCPN_CODE")
    private String ocpnCode;

    @Column(name = "OCPN_DESC")
    private String ocpnDesc;

    @Column(name = "OCPN_CLASS_CODE")
    private String ocpnClassCode;

    @Column(name = "EMPLOYMENT_STATUS")
    private String employmentStatus;

    @Column(name = "PERSON_EMPLOYEE_ID")
    private String personEmployeeId;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;
}

