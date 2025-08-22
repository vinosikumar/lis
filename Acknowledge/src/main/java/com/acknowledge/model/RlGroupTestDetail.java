package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_GROUP_TEST_DETAIL table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_GROUP_TEST_DETAIL")
public class RlGroupTestDetail {

  @Id
  @Column(name = "TEST_CODE")
  private String testCode;

  @Column(name = "GROUP_TEST_CODE")
  private String groupTestCode;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "MODIFIED_DATE")
  private Date modifiedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

}
