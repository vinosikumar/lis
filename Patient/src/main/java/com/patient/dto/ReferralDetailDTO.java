package com.patient.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Data Transfer Object for ReferralDetail.
 */
@Data
public class ReferralDetailDTO {

    private String referralCode;

    private String languageId;

    private Integer orderBy;

    private String longDesc;

    private String shortDesc;

    private String longName;

    private String healthcareSettingType;

    private String sourceUseAtRegnYn;

    private String sourceUseAtVisitYn;

    private String sourceUseAtAdmYn;

    private String destUseAtConclYn;

    private String destUseAtDischYn;

    private String addLn1;

    private String addLn2;

    private String addLn3;

    private String addLn4;

    private String addPostalCode;

    private String addCountryCode;

    private String telNo;

    private String faxNo;

    private String emailId;

    private String orgType;

    private String applicabilityForDirectOrd;

    private String linkedFacilityId;

    private String sourceUseAtLbOrdYn;

    private String sourceUseAtRdOrdYn;

    private String sourceUseAtPhOrdYn;

    private String extPatSerGrpCode;

    private String contactName;

    private String contactNameTitle;

    private String applicabilityForTissueColl;

    private String sourceDonorPrefix;

    private String donorSerGrpCode;

    private String sourceExtPatPrefix;

    private Date effDateFrom;

    private Date effDateTo;

    private String effStatus;

    private String addedById;

    private LocalDateTime addedDate;

    private String addedAtWsNo;

    private String addedFacilityId;

    private String modifiedById;

    private LocalDateTime modifiedDate;

    private String modifiedAtWsNo;

    private String modifiedFacilityId;
}

