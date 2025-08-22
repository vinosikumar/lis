package com.order.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_FIELD_VALUES")
public class OrOrderFieldValues {

  @Id
  @Column(name = "ORDER_ID", nullable = false, length = 50)
  private String orderId;

  @Column(name = "ORDER_SEQ_NUM")
  private Integer orderSeqNum;

  @Column(name = "ORDER_FIELD_MNEMONIC", length = 100)
  private String orderFieldMnemonic;

  @Column(name = "ORDER_FIELD_TYPE", length = 50)
  private String orderFieldType;

  @Column(name = "ORDER_LABEL_TEXT", length = 255)
  private String orderLabelText;

  @Column(name = "ORDER_FIELD_VALUE", length = 255)
  private String orderFieldValue;

  @Column(name = "ACCEPT_OPTION", length = 50)
  private String acceptOption;

  @Column(name = "DEPENDENCY_YN", length = 1)
  private String dependencyYn;

  @Column(name = "FORMAT_SEQ_NUM")
  private Integer formatSeqNum;

  @Column(name = "ADDED_BY_ID", length = 50)
  private String addedById;

  @Column(name = "ADDED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private Date addedDate;

  @Column(name = "ADDED_AT_WS_NO", length = 50)
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID", length = 50)
  private String addedFacilityId;

  @Column(name = "MODIFIED_BY_ID", length = 50)
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  @Temporal(TemporalType.TIMESTAMP)
  private Date modifiedDate;

  @Column(name = "MODIFIED_AT_WS_NO", length = 50)
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID", length = 50)
  private String modifiedFacilityId;

  @Column(name = "ORDER_DISCR_MSR_UNIT", length = 50)
  private String orderDiscrMsrUnit;

  @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
  private String dataLifeCycleFlag;

}