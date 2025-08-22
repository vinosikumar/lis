package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing the Person Address Details table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MP_EXT_PER_ADDRESSES")
public class PersonAddress {

    @Id
    @Column(name = "PERSON_ID")
    private String personId;

    @Column(name = "ADDR1_TYPE")
    private String addr1Type;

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

    @Column(name = "COUNTRY1_CODE")
    private String country1Code;

    @Column(name = "CONTACT1_NAME")
    private String contact1Name;

    @Column(name = "INVALID1_YN")
    private String invalid1Yn;

    @Column(name = "ADDR2_TYPE")
    private String addr2Type;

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

    @Column(name = "RES_AREA2_CODE")
    private String resArea2Code;

    @Column(name = "RES_TOWN2_CODE")
    private String resTown2Code;

    @Column(name = "REGION2_CODE")
    private String region2Code;

    @Column(name = "COUNTRY2_CODE")
    private String country2Code;

    @Column(name = "CONTACT2_NAME")
    private String contact2Name;

    @Column(name = "INVALID2_YN")
    private String invalid2Yn;

    @Column(name = "ADDR3_TYPE")
    private String addr3Type;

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

    @Column(name = "COUNTRY3_CODE")
    private String country3Code;

    @Column(name = "CONTACT3_NAME")
    private String contact3Name;

    @Column(name = "INVALID3_YN")
    private String invalid3Yn;

    @Column(name = "ADDR4_TYPE")
    private String addr4Type;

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

    @Column(name = "CONTACT4_NAME")
    private String contact4Name;

    @Column(name = "INVALID4_YN")
    private String invalid4Yn;

    @Column(name = "ADDR5_TYPE")
    private String addr5Type;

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

    @Column(name = "CONTACT5_NAME")
    private String contact5Name;

    @Column(name = "INVALID5_YN")
    private String invalid5Yn;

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

