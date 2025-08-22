package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OP_CLINIC_LANG_VW")
public class OpClinicLang {

  @Id
  @Column(name = "FACILITY_ID")
  private String facilityId;

  @Column(name = "CLINIC_CODE")
  private String clinicCode;

  @Column(name = "LANGUAGE_ID")
  private String languageId;

  @Column(name = "ORDBY")
  private Integer orderBy;

  @Column(name = "LONG_DESC")
  private String longDesc;

  @Column(name = "SHORT_DESC")
  private String shortDesc;

  @Column(name = "CARE_LOCN_TYPE_IND")
  private String careLocationTypeInd;

  @Column(name = "CLINIC_TYPE")
  private String clinicType;

  @Column(name = "SPECIALIST_CLINIC_YN")
  private String specialistClinicYn;

  @Column(name = "WORKING_DAY_1")
  private String workingDay1;

  @Column(name = "WORKING_DAY_2")
  private String workingDay2;

  @Column(name = "WORKING_DAY_3")
  private String workingDay3;

  @Column(name = "WORKING_DAY_4")
  private String workingDay4;

  @Column(name = "WORKING_DAY_5")
  private String workingDay5;

  @Column(name = "WORKING_DAY_6")
  private String workingDay6;

  @Column(name = "WORKING_DAY_7")
  private String workingDay7;

  @Column(name = "WORKING_DAY_START_TIME")
  private Date workingDayStartTime;

  @Column(name = "WORKING_DAY_END_TIME")
  private Date workingDayEndTime;

  @Column(name = "BASE_SLOT_SLAB_TIME")
  private Date baseSlotSlabTime;

  @Column(name = "PRIMARY_RESOURCE_CLASS")
  private String primaryResourceClass;

  @Column(name = "MR_LOCATION_CODE")
  private String mrLocationCode;

  @Column(name = "MR_SECTION_TYPE")
  private String mrSectionType;

  @Column(name = "MR_SECTION_CODE")
  private String mrSectionCode;

  @Column(name = "ONLINE_MR_NOTFN_YN")
  private String onlineMrNotificationYn;

  @Column(name = "AGE_GROUP_CODE")
  private String ageGroupCode;

  @Column(name = "LEVEL_OF_CARE_IND")
  private String levelOfCareInd;

  @Column(name = "SPECIALITY_CODE")
  private String specialityCode;

  @Column(name = "DEPT_CODE")
  private String deptCode;

  @Column(name = "SECTION_CODE")
  private String sectionCode;

  @Column(name = "SERVICE_CODE")
  private String serviceCode;

  @Column(name = "PRACT_TYPE")
  private String practType;

  @Column(name = "OPEN_TO_ALL_PRACT_YN")
  private String openToAllPractYn;

  @Column(name = "EFF_DATE_FROM")
  private Date effectiveDateFrom;

  @Column(name = "EFF_DATE_TO")
  private Date effectiveDateTo;

  @Column(name = "EFF_STATUS")
  private String effectiveStatus;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  private Date modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

}
