package com.emlis.common.model;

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
@Table(name = "RL_SECTION_CODE")
public class SectionCode {

  @Id
  @Column(name = "SECTION_CODE", nullable = false)
  private String sectionCode;

  @Column(name = "OPERATING_FACILITY_ID")
  private String operatingFacilityId;

  @Column(name = "SITE_CODE")
  private String siteCode;

  @Column(name = "SPECIMEN_PREFIX")
  private Integer specimenPrefix;

  @Column(name = "ORDER_TYPE_CODE")
  private String orderTypeCode;

  @Column(name = "LABEL_GEN_DIRECT_REGN_YN")
  private String labelGenDirectRegnYn;

  @Column(name = "DEFAULT_SPECIMEN_NO")
  private Integer defaultSpecimenNo;

  @Column(name = "NEXT_SPECIMEN_NO")
  private Integer nextSpecimenNo;

  @Column(name = "LAST_NUM_DATE_TIME")
  private Date lastNumDateTime;

  @Column(name = "CONTACT_PERSON")
  private String contactPerson;

  @Column(name = "TEL_NUM")
  private String telNum;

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

  @Column(name = "SHORT_NAME")
  private String shortName;

  @Column(name = "STATUS")
  private String status;

  @Column(name = "SECTION_IND")
  private String sectionInd;

}
