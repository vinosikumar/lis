package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_ANALYZER_REQUESTS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyzerRequest {

  @Id
  @Column(name = "ID", nullable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "SPECIMEN_NO", nullable = false)
  private String specimenNo;

  @Column(name = "OPERATING_FACILITY_ID", nullable = false)
  private String operatingFacilityId;

  @Column(name = "INSTRUMENT_CODE")
  private String instrumentCode;

  @Column(name = "FOREGROUND_FLAG")
  private String foregroundFlag;

  @Column(name = "WORKLIST_NAME")
  private String worklistName;

  @Column(name = "WORKLIST_SPECIMEN_YN")
  private String worklistSpecimenYn;

  @Column(name = "SEND_FLAG")
  private String sendFlag;

  @Column(name = "SECTION_CODE")
  private String sectionCode;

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

  @Column(name = "UNIT_NO")
  private String unitNo;
}
