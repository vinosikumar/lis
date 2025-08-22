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
@Table(name = "IP_NURSING_UNIT_LANG_VW")
public class IpNursingUnitLang {

  @Id
  @Column(name = "FACILITY_ID")
  private String facilityId;

  @Column(name = "NURSING_UNIT_CODE")
  private String nursingUnitCode;

  @Column(name = "LANGUAGE_ID")
  private String languageId;

  @Column(name = "ORDBY")
  private Integer ordby;

  @Column(name = "LONG_DESC")
  private String longDesc;

  @Column(name = "SHORT_DESC")
  private String shortDesc;

  @Column(name = "NURSING_UNIT_TYPE_CODE")
  private String nursingUnitTypeCode;

  @Column(name = "LOCN_TYPE")
  private String locnType;

  @Column(name = "AGE_GROUP_CODE")
  private String ageGroupCode;

  @Column(name = "DEPT_CODE")
  private String deptCode;

  @Column(name = "SERVICE_CODE")
  private String serviceCode;

  @Column(name = "SERVICE_SHORT_DESC")
  private String serviceShortDesc;

  @Column(name = "FS_LOCN_CODE")
  private String fsLocnCode;

  @Column(name = "INCL_FOR_HOSP_OCCUP_CALC_YN")
  private String inclForHospOccupCalcYn;

  @Column(name = "ALLOW_EMERG_TRF_YN")
  private String allowEmergTrfYn;

  @Column(name = "TEMPORARY_LOCATION_YN")
  private String temporaryLocationYn;

  @Column(name = "TEACHING_LOCATION_YN")
  private String teachingLocationYn;

  @Column(name = "ALLOW_PSEUDO_BED_YN")
  private String allowPseudoBedYn;

  @Column(name = "GENERATE_PSEUDO_BED_SRL_YN")
  private String generatePseudoBedSrlYn;

  @Column(name = "CHECK_SAME_SEX_IN_ROOM_YN")
  private String checkSameSexInRoomYn;

  @Column(name = "PREFIX_FOR_PSEUDO_BED_SRL_NO")
  private String prefixForPseudoBedSrlNo;

  @Column(name = "NEXT_PSEUDO_BED_SRL")
  private Integer nextPseudoBedSrl;

  @Column(name = "MAX_PSEUDO_BED_SRL")
  private Integer maxPseudoBedSrl;

  @Column(name = "NUM_OF_BEDS")
  private Integer numOfBeds;

  @Column(name = "NUM_OF_PSEUDO_BEDS")
  private String numOfPseudoBeds;

  @Column(name = "NUM_OF_BEDS_OCCUPIED")
  private Integer numOfBedsOccupied;

  @Column(name = "ONLINE_MR_NOTFN_YN")
  private String onlineMrNotfnYn;

  @Column(name = "AUTO_FILE_TRANSFER_YN")
  private String autoFileTransferYn;

  @Column(name = "EFF_STATUS")
  private String effStatus;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  private Date modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

  @Column(name = "ALLOW_NEW_BORN_REGN_YN")
  private String allowNewBornRegnYn;

  @Column(name = "PATIENT_CLASS")
  private String patientClass;

  @Column(name = "DFLT_FILE_TYPE_CODE")
  private String dfltFileTypeCode;

  @Column(name = "LEVEL_OF_CARE_CODE")
  private String levelOfCareCode;

  @Column(name = "MR_SECTION_CODE")
  private String mrSectionCode;

  @Column(name = "MR_SECTION_TYPE")
  private String mrSectionType;

  @Column(name = "RELEASE_BED_ON_LEAVE_YN")
  private String releaseBedOnLeaveYn;

  @Column(name = "SECTION_CODE")
  private String sectionCode;

}
