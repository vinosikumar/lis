package com.facility.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_FACILITY_PARAM")
public class SmFacilityParam {

    @Id
    @Column(name = "FACILITY_ID", nullable = false)
    private String facilityId;

    @Column(name = "FACILITY_NAME")
    private String facilityName;

    @Column(name = "SITE_ID")
    private String siteId;

    @Column(name = "ADDR_LINE1")
    private String addrLine1;

    @Column(name = "ADDR_LINE2")
    private String addrLine2;

    @Column(name = "ADDR_LINE3")
    private String addrLine3;

    @Column(name = "ADDR_LINE4")
    private String addrLine4;

    @Column(name = "ADDR_POSTAL_CODE")
    private String addrPostalCode;

    @Column(name = "COUNTRY_CODE")
    private String countryCode;

    @Column(name = "RES_AREA_CODE")
    private String resAreaCode;

    @Column(name = "RES_TOWN_CODE")
    private String resTownCode;

    @Column(name = "REGION_CODE")
    private String regionCode;

    @Column(name = "TEL_NO1")
    private String telNo1;

    @Column(name = "TEL_NO2")
    private String telNo2;

    @Column(name = "TEL_NO3")
    private String telNo3;

    @Column(name = "TEL_NO4")
    private String telNo4;

    @Column(name = "FAX_NO")
    private String faxNo;

    @Column(name = "EMAIL_ID")
    private String emailId;

    @Column(name = "WEBSITE_ID")
    private String websiteId;

    @Column(name = "HEAD_OF_FACILITY_NAME")
    private String headOfFacilityName;

    @Column(name = "HEAD_OF_FACILITY_JOB_TITLE")
    private String headOfFacilityJobTitle;

    @Column(name = "LICENSE_NO")
    private String licenseNo;

    @Column(name = "FACILITY_TYPE")
    private String facilityType;

    @Column(name = "MASTER_FACILITY_ID")
    private String masterFacilityId;

    @Column(name = "HCARE_SETTING_TYPE_CODE")
    private String hcareSettingTypeCode;

    @Column(name = "FACILITY_CLASS")
    private String facilityClass;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "APP_SERVER_IP")
    private String appServerIp;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "WS_BY_IP_NAME")
    private String wsByIpName;

    @Column(name = "FAX_INTERFACE_YN")
    private String faxInterfaceYn;

    @Column(name = "MAIL_INTERFACE_YN")
    private String mailInterfaceYn;

    @Column(name = "DISPLAY_SITE_NAME_YN")
    private String displaySiteNameYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "FACILITY_LOGO")
    private byte[] facilityLogo;

    @Column(name = "FACILITY_LEVEL_CODE")
    private String facilityLevelCode;

    @Column(name = "FACILITY_IMAGE_FILE_NAME")
    private String facilityImageFileName;

    @Column(name = "ADDR_LINE1_LOC_LANG")
    private String addrLine1LocLang;

    @Column(name = "ADDR_LINE2_LOC_LANG")
    private String addrLine2LocLang;

    @Column(name = "ADDR_LINE3_LOC_LANG")
    private String addrLine3LocLang;

    @Column(name = "ADDR_LINE4_LOC_LANG")
    private String addrLine4LocLang;

    @Column(name = "CURR_DB")
    private String currDb;

    @Column(name = "FACILITY_LOOKUP_URL")
    private String facilityLookupUrl;

    @Column(name = "APPL_URL_3TF")
    private String applUrl3tf;

    @Column(name = "GSTIN_FACILITY")
    private String gstinFacility;

    @Column(name = "VAT_NO")
    private String vatNo;

    @Column(name = "REPORT_DB")
    private String reportDb;

    @Column(name = "DIR_MAIN_DTL")
    private String dirMainDtl;
}
