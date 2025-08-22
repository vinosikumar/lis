package com.acknowledge.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_REFERRAL_LANG_VW")
public class RlReferralLangVw {

    @Id
    @Column(name = "REFERRAL_CODE", nullable = false)
    private String referralCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer ordBy;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "REFERRAL_PREFIX")
    private String referralPrefix;

    @Column(name = "SOURCE_GROUP_CODE")
    private String sourceGroupCode;

    @Column(name = "NO_OF_COPIES")
    private String noOfCopies;

    @Column(name = "RES_AREA_CODE")
    private String resAreaCode;

    @Column(name = "REGION_CODE")
    private String regionCode;

    @Column(name = "ADDR1_LINE_1")
    private String addr1Line1;

    @Column(name = "ADDR1_LINE_2")
    private String addr1Line2;

    @Column(name = "ADDR1_LINE_3")
    private String addr1Line3;

    @Column(name = "TEL_NUM")
    private String telNum;

    @Column(name = "CONTACT_PERSON")
    private String contactPerson;

    @Column(name = "ENTITY_ID")
    private String entityId;

    @Column(name = "APPLICABLE_TO_REF_EXT_BOTH")
    private String applicableToRefExtBoth;

    @Column(name = "NEXT_DONOR_ID")
    private String nextDonorId;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

}
