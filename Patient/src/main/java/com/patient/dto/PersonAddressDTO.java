package com.patient.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for PersonAddress.
 */
@Data
public class PersonAddressDTO {

    private String personId;

    private String addr1Type;

    private String addr1Line1;

    private String addr1Line2;

    private String addr1Line3;

    private String addr1Line4;

    private String postal1Code;

    private String country1Code;

    private String contact1Name;

    private String invalid1Yn;

    private String addr2Type;

    private String addr2Line1;

    private String addr2Line2;

    private String addr2Line3;

    private String addr2Line4;

    private String postal2Code;

    private String resArea2Code;

    private String resTown2Code;

    private String region2Code;

    private String country2Code;

    private String contact2Name;

    private String invalid2Yn;

    private String addr3Type;

    private String addr3Line1;

    private String addr3Line2;

    private String addr3Line3;

    private String addr3Line4;

    private String postal3Code;

    private String country3Code;

    private String contact3Name;

    private String invalid3Yn;

    private String addr4Type;

    private String addr4Line1;

    private String addr4Line2;

    private String addr4Line3;

    private String addr4Line4;

    private String postal4Code;

    private String country4Code;

    private String contact4Name;

    private String invalid4Yn;

    private String addr5Type;

    private String addr5Line1;

    private String addr5Line2;

    private String addr5Line3;

    private String addr5Line4;

    private String postal5Code;

    private String country5Code;

    private String contact5Name;

    private String invalid5Yn;

    private String addedById;

    private LocalDateTime addedDate;

    private String addedAtWsNo;

    private String addedFacilityId;

    private String modifiedById;

    private LocalDateTime modifiedDate;

    private String modifiedAtWsNo;

    private String modifiedFacilityId;
}

