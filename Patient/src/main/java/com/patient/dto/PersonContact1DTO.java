package com.patient.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class PersonContact1DTO {
    private String personId;
    private String contact1Name;
    private String contact1Relation;
    private String contact1NatIdNo;
    private Date contact1BirthDate;
    private String job1Title;
    private String contact1OthAltIdType;
    private String contact1OthAltIdNo;
    private String contact1AltId1No;
    private String contact1AltId2No;
    private String contact1AltId3No;
    private String contact1AltId4No;
    private String addr1Line1;
    private String addr1Line2;
    private String addr1Line3;
    private String addr1Line4;
    private String contact1ResAreaCode;
    private String contact1ResTownCode;
    private String contact1ResRegionCode;
    private String postal1Code;
    private String country1Code;
    private String res1TelNo;
    private String contact1MobTelNo;
    private String off1TelNo;
    private String contact1EmailId;
    private String addedById;
    private String addedFacilityId;
    private String modifiedById;
    private String modifiedFacilityId;
    private String contact1Role;
    private String contact2Role;
    private LocalDateTime addedDate;
    private String addedAtWsNo;
    private LocalDateTime modifiedDate;
    private String modifiedAtWsNo;


}
