package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_INTERVAL_TEST_TEMP")
public class RlIntervalTestTemp {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID", nullable = false)
  private Integer id;

  @Column(name = "SPECIMEN_NO", nullable = false)
  private Long specimenNo;

  @Column(name = "OPERATING_FACILITY_ID", nullable = false)
  private String operatingFacilityId;

  @Column(name = "USER_ID", nullable = false)
  private String userId;

  @Column(name = "SESSION_ID", nullable = false)
  private Integer sessionId;

  @Column(name = "TEST_CODE", nullable = false)
  private String testCode;

  @Column(name = "GROUP_TEST_CODE", nullable = false)
  private String groupTestCode;


  @Column(name = "SEQ_NO", nullable = false)
  private Integer seqNo;

  @Column(name = "TO_BE_CANCELLED_YN", nullable = false)
  private String toBeCancelledYn;

  @Column(name = "COLLECTION_DATE_TIME", nullable = false)
  private LocalDateTime collectionDateTime;

  @Column(name = "DATA_LIFE_CYCLE_FLAG", nullable = false)
  private String dataLifeCycleFlag;


}
