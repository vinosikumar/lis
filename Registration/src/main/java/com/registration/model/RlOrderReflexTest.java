package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_ORDER_REFLEX_TEST")
public class RlOrderReflexTest {

  @Id
  @Column(name = "TEST_CODE", nullable = false)
  private String testCode;

  @Column(name = "REFLEX_TEST_CODE")
  private String reflexTestCode;

  @Column(name = "BILL_YN")
  private String billYn;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private Date addedDate;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private Date modifiedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

}
