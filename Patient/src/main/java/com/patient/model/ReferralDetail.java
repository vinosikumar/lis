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
 * Entity representing the REFERRAL_DETAILS table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "AM_REFERRAL_LANG_VW")
public class ReferralDetail {

    @Id
    @Column(name = "REFERRAL_CODE")
    private String referralCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Integer orderBy;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "LONG_NAME")
    private String longName;

    @Column(name = "HEALTHCARE_SETTING_TYPE")
    private String healthcareSettingType;

    @Column(name = "SOURCE_USE_AT_REGN_YN")
    private String sourceUseAtRegnYn;

    @Column(name = "SOURCE_USE_AT_VISIT_YN")
    private String sourceUseAtVisitYn;

    @Column(name = "SOURCE_USE_AT_ADM_YN")
    private String sourceUseAtAdmYn;

    @Column(name = "DEST_USE_AT_CONCL_YN")
    private String destUseAtConclYn;

    @Column(name = "DEST_USE_AT_DISCH_YN")
    private String destUseAtDischYn;

    @Column(name = "ADD_LN1")
    private String addLn1;

    @Column(name = "ADD_LN2")
    private String addLn2;

    @Column(name = "ADD_LN3")
    private String addLn3;

    @Column(name = "ADD_LN4")
    private String addLn4;

    @Column(name = "ADD_POSTAL_CODE")
    private String addPostalCode;

    @Column(name = "ADD_COUNTRY_CODE")
    private String addCountryCode;

    @Column(name = "TEL_NO")
    private String telNo;

    @Column(name = "FAX_NO")
    private String faxNo;

    @Column(name = "EMAIL_ID")
    private String emailId;

    @Column(name = "ORG_TYPE")
    private String orgType;

    @Column(name = "APPLICABILITY_FOR_DIRECT_ORD")
    private String applicabilityForDirectOrd;

    @Column(name = "LINKED_FACILITY_ID")
    private String linkedFacilityId;

    @Column(name = "SOURCE_USE_AT_LB_ORD_YN")
    private String sourceUseAtLbOrdYn;

    @Column(name = "SOURCE_USE_AT_RD_ORD_YN")
    private String sourceUseAtRdOrdYn;

    @Column(name = "SOURCE_USE_AT_PH_ORD_YN")
    private String sourceUseAtPhOrdYn;

    @Column(name = "EXT_PAT_SER_GRP_CODE")
    private String extPatSerGrpCode;

    @Column(name = "CONTACT_NAME")
    private String contactName;

    @Column(name = "CONTACT_NAME_TITLE")
    private String contactNameTitle;

    @Column(name = "APPLICABILITY_FOR_TISSUE_COLL")
    private String applicabilityForTissueColl;

    @Column(name = "SOURCE_DONOR_PREFIX")
    private String sourceDonorPrefix;

    @Column(name = "DONOR_SER_GRP_CODE")
    private String donorSerGrpCode;

    @Column(name = "SOURCE_EXT_PAT_PREFIX")
    private String sourceExtPatPrefix;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "EFF_STATUS")
    private String effStatus;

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

