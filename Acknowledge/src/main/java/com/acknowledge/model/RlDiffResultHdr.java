package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_DIFF_RESULT_HDR table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_DIFF_RESULT_HDR")
public class RlDiffResultHdr {

  @Id
  @Column(name = "OPERATING_FACILITY_ID")
  private String operatingFacilityId;

  @Column(name = "PATIENT_ID")
  private String patientId;

  @Column(name = "SPECIMEN_NO")
  private Long specimenNo;

  @Column(name = "TOXIN_CODE")
  private String toxinCode;

  @Column(name = "TOXIN_RESULT")
  private String toxinResult;

  @Column(name = "NRBC_CODE")
  private String nrbcCode;

  @Column(name = "NRBC_RESULT")
  private String nrbcResult;

  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "SPEC_REGD_DATE_TIME")
  private Date specRegdDateTime;

  @Column(name = "ACTUAL_CELL_COUNT")
  private Long actualCellCount;

  @Column(name = "USER_CELL_COUNT")
  private Long userCellCount;

  @Column(name = "WBC_CORRECTION_YN")
  private String wbcCorrectionYn;

  @Column(name = "CANCELLED_YN")
  private String cancelledYn;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Temporal(TemporalType.TIMESTAMP)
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

  @Column(name = "STATUS")
  private String status;

  @Column(name = "DATA_LIFE_CYCLE_FLAG")
  private String dataLifeCycleFlag;

}
