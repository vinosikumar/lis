package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_NEONATE_MOTHER_SPECIMENS")
public class NeonateMotherSpecimen {

  @Id
  @Column(name = "SPECIMEN_NO")
  private Long specimenNo;

  @Column(name = "OPERATING_FACILITY_ID", nullable = false)
  private String operatingFacilityId;

  @Column(name = "ORDER_ID", nullable = false)
  private String orderId;

  @Column(name = "ORDER_TYPE_CODE")
  private String orderTypeCode;

  @Column(name = "NN_SPECIMEN_NO")
  private Long nnSpecimenNo;

  @Column(name = "PATIENT_ID")
  private String patientId;

  @Column(name = "CANCELLED_YN")
  private String cancelledYn;

  @Column(name = "SPECIMEN_COLLECT_DATE_TIME")
  private Date specimenCollectDateTime;

  @Column(name = "NN_SPECIMEN_NO_YN")
  private String nnSpecimenNoYn;

  @Column(name = "ADDED_DATE")
  private LocalDateTime addedDate;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_DATE")
  private LocalDateTime modifiedDate;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

  @Column(name = "DATA_LIFE_CYCLE_FLAG")
  private String dataLifeCycleFlag;


}
