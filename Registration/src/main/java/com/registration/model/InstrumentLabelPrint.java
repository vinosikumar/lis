package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_INSTRUMENT_LABEL_PRINT")
public class InstrumentLabelPrint {

  @Id
  @Column(name = "INSTRUMENT_CODE", nullable = false)
  private String instrumentCode;

  @Column(name = "OPERATING_FACILITY_ID")
  private String operatingFacilityId;

  @Column(name = "WS_NO")
  private String wsNo;

  @Column(name = "SPEC_LABEL_YN")
  private String specLabelYn;

  @Column(name = "COLL_LABEL_YN")
  private String collLabelYn;

  @Column(name = "ALIQUOT_LABEL_YN")
  private String aliquotLabelYn;

  @Column(name = "SLIDE_LABEL_YN")
  private String slideLabelYn;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private LocalDateTime addedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private LocalDateTime modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;
}

