package com.result.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "AM_REFERRAL")
public class AmReferral {

	@Id
	@Column(name = "REFERRAL_CODE", length = 6, nullable = false)
	private String referralCode;

	@Column(name = "LONG_DESC", length = 30, nullable = false)
	private String longDesc;

	@Column(name = "SHORT_DESC", length = 30, nullable = false)
	private String shortDesc;

	@Column(name = "HEALTHCARE_SETTING_TYPE", length = 2)
	private String healthcareSettingType;

	@Column(name = "ORG_TYPE", length = 1)
	private String orgType;

	@Column(name = "SOURCE_USE_AT_REGN_YN", length = 1, nullable = false)
	private String sourceUseAtRegnYn = "N";

	@Column(name = "SOURCE_USE_AT_VISIT_YN", length = 1, nullable = false)
	private String sourceUseAtVisitYn = "N";

	@Column(name = "SOURCE_USE_AT_ADM_YN", length = 1, nullable = false)
	private String sourceUseAtAdmYn = "N";

	@Column(name = "APPLICABILITY_FOR_DIRECT_ORD", length = 1, nullable = false)
	private String applicabilityForDirectOrd = "N";

	@Column(name = "LINKED_FACILITY_ID", length = 2)
	private String linkedFacilityId;

	@Column(name = "SOURCE_USE_AT_LB_ORD_YN", length = 1, nullable = false)
	private String sourceUseAtLbOrdYn = "N";

	@Column(name = "SOURCE_USE_AT_RD_ORD_YN", length = 1, nullable = false)
	private String sourceUseAtRdOrdYn = "N";

	@Column(name = "SOURCE_USE_AT_PH_ORD_YN", length = 1, nullable = false)
	private String sourceUseAtPhOrdYn = "N";

	@Column(name = "SOURCE_EXT_PAT_PREFIX", length = 2)
	private String sourceExtPatPrefix;

	@Column(name = "EXT_PAT_SER_GRP_CODE", length = 3)
	private String extPatSerGrpCode;

	@Column(name = "CONTACT_NAME", length = 40)
	private String contactName;

	@Column(name = "CONTACT_NAME_TITLE", length = 40)
	private String contactNameTitle;

	@Column(name = "APPLICABILITY_FOR_TISSUE_COLL", length = 1)
	private String applicabilityForTissueColl;

	@Column(name = "SOURCE_DONOR_PREFIX", length = 2)
	private String sourceDonorPrefix;

	@Column(name = "DONOR_SER_GRP_CODE", length = 3)
	private String donorSerGrpCode;

	@Column(name = "DEST_USE_AT_CONCL_YN", length = 1, nullable = false)
	private String destUseAtConclYn = "N";

	@Column(name = "DEST_USE_AT_DISCH_YN", length = 1, nullable = false)
	private String destUseAtDischYn = "N";

	@Column(name = "ADD_LN1", length = 30)
	private String addLn1;

	@Column(name = "ADD_LN2", length = 30)
	private String addLn2;

	@Column(name = "ADD_LN3", length = 30)
	private String addLn3;

	@Column(name = "ADD_LN4", length = 30)
	private String addLn4;

	@Column(name = "ADD_POSTAL_CODE", length = 8)
	private String addPostalCode;

	@Column(name = "ADD_COUNTRY_CODE", length = 4)
	private String addCountryCode;

	@Column(name = "TEL_NO", length = 18)
	private String telNo;

	@Column(name = "FAX_NO", length = 18)
	private String faxNo;

	@Column(name = "EMAIL_ID", length = 50)
	private String emailId;

	@Column(name = "REGION_CODE", length = 6)
	private String regionCode;

	@Column(name = "RES_AREA_CODE", length = 6)
	private String resAreaCode;

	@Column(name = "RES_TOWN_CODE", length = 6)
	private String resTownCode;

	@Column(name = "EFF_DATE_FROM")
	private Date effDateFrom;

	@Column(name = "EFF_DATE_TO")
	private Date effDateTo;

	@Column(name = "EFF_STATUS", length = 1, nullable = false)
	private String effStatus;

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false)
	private String addedById = "USER";

	@Column(name = "ADDED_DATE", nullable = false)
	private Date addedDate = new Date();

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE", nullable = false)
	private Date modifiedDate = new Date();

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;

	@Column(name = "LONG_NAME", length = 100)
	private String longName;

}
