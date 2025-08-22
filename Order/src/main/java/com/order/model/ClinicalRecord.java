package com.order.model;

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
@Table(name = "RL_PATIENT_CLINICAL_TEXT")
public class ClinicalRecord {

  @Id
  @Column(name = "OPERATING_FACILITY_ID")
  private String operatingFacilityId;

  @Column(name = "SPECIMEN_NO")
  private Long specimenNo;

  @Column(name = "PATIENT_ID")
  private String patientId;

  @Column(name = "CLINICAL_TEXT_CODE")
  private String clinicalTextCode;

  @Column(name = "CLINICAL_TEXT")
  private String clinicalText;

  @Column(name = "SERIAL_NO")
  private Long serialNo;

  @Column(name = "ORDER_QUESTIONNAIRE_YN")
  private String orderQuestionnaireYn;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "ADDED_DATE")
  private Date addedDate;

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

  @Column(name = "DATA_LIFE_CYCLE_FLAG")
  private String dataLifeCycleFlag;

}
