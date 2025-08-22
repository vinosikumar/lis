package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "RL_REFERRAL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlReferral {

    @Id
    @Column(name = "REFERRAL_CODE", nullable = false, length = 18)
    private String referralCode;

    @Column(name = "LONG_DESC", nullable = false, length = 90)
    private String longDesc;

    @Column(name = "SHORT_DESC", nullable = false, length = 90)
    private String shortDesc;

    @Column(name = "REFERRAL_PREFIX", length = 6)
    private String referralPrefix;

    @Column(name = "SOURCE_GROUP_CODE", length = 9)
    private String sourceGroupCode;

    @Column(name = "NO_OF_COPIES")
    private String noOfCopies;

    @Column(name = "RES_AREA_CODE", length = 24)
    private String resAreaCode;

    @Column(name = "REGION_CODE", length = 12)
    private String regionCode;

    @Column(name = "ADDR1_LINE_1", length = 90)
    private String addr1Line1;

    @Column(name = "ADDR1_LINE_2", length = 90)
    private String addr1Line2;

    @Column(name = "ADDR1_LINE_3", length = 90)
    private String addr1Line3;

    @Column(name = "TEL_NUM", length = 54)
    private String telNum;

    @Column(name = "CONTACT_PERSON", length = 120)
    private String contactPerson;

    @Column(name = "ENTITY_ID", length = 6)
    private String entityId;

    @Column(name = "APPLICABLE_TO_REF_EXT_BOTH", nullable = false, length = 3)
    private String applicableToRefExtBoth;

    @Column(name = "NEXT_DONOR_ID")
    private String nextDonorId;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 90)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 90)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 90)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 6)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 90)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 6)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;
}
