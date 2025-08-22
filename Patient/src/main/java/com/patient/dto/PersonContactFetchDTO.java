package com.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonContactFetchDTO {

    private String contact1Relation;

    private String contact1Name;

    private Date contact1BirthDate;

    private String contact1OthAltIdType;

    private String contact1OthAltIdNo;

    private String addr1Line1;

    private String addr1Line2;

    private String addr1Line3;

    private String addr1Line4;

    private String postal1Code;

    private String contact1ResTownCode;

    private String contact1ResAreaCode;

    private String contact1ResRegionCode;

    private String country1Code;

    private String res1TelNo;

    private String off1TelNo;

    private String contact1MobTelNo;

    private String contact1EmailId;

    private String contact1ResAreaDesc;

    private String contact1ResTownDesc;

    private String contact1ResRegionDesc;

    private String contact1RelationDesc;

    private String postal1Desc;

    private String country1Desc;

    private String organizationName;

    private String contact3Name;

    private String addr3Line1;

    private String addr3Line2;

    private String addr3Line3;

    private String addr3Line4;

    private String res3TelNo;

    private String off3TelNo;

    private String personEmployeeId;

    private String contact3ResTownCode;

    private String contact3ResAreaCode;

    private String contact3ResRegionCode;

    private String postal3Code;

    private String country3Code;

    private String contact3ResTownDesc;

    private String contact3ResAreaDesc;

    private String contact3ResRegionDesc;

    private String postal3Desc;

    private String country3Desc;

    private String ocpnClassCode;

    private String ocpnCode;

    private String ocpnDesc;

    private String employmentStatus;


}
