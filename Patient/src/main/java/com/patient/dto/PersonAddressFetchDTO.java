package com.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonAddressFetchDTO {
    private String addr1Line1;

    private String addr1Line2;

    private String addr1Line3;

    private String addr1Line4;

    private String addr2Line1;

    private String addr2Line2;

    private String addr2Line3;

    private String addr2Line4;

    private String postal2Code;

    private String resArea2Code;

    private String resTown2Code;

    private String region2Code;

    private String country2Code;

    private String postal1Code;

    private String postal1Desc;

    private String country1Code;

    private String country1Desc;

    private String region2Desc;

    private String postal2Desc;

    private String country2Desc;

    private String resTown2Desc;

    private String resAreaCode;

    private String resAreaDesc;

    private String regionCode;

    private String regionDesc;

    private String resTownCode;

    private String resTownDesc;

    private String resArea2Desc;
}