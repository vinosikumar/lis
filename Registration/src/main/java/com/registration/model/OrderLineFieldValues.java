package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "OR_ORDER_LINE_FIELD_VALUES")
@Data
public class OrderLineFieldValues {

    @Id
    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "ORDER_LINE_NUM")
    private Integer orderLineNum;

    @Column(name = "ORDER_LINE_FIELD_LEVEL")
    private String orderLineFieldLevel;

    @Column(name = "ORDER_LINE_SEQ_NUM")
    private Integer orderLineSeqNum;

    @Column(name = "ORDER_LINE_FIELD_MNEMONIC")
    private String orderLineFieldMnemonic;

    @Column(name = "ORDER_LINE_FIELD_TYPE")
    private String orderLineFieldType;

    @Column(name = "ORDER_LINE_LABEL_TEXT")
    private String orderLineLabelText;

    @Column(name = "ORDER_LINE_FIELD_VALUE")
    private String orderLineFieldValue;

    @Column(name = "ORDER_LINE_DOSE_QTY_VALUE")
    private Double orderLineDoseQtyValue;

    @Column(name = "ORDER_LINE_DOSE_QTY_UNIT")
    private String orderLineDoseQtyUnit;

    @Column(name = "ACCEPT_OPTION")
    private String acceptOption;

    @Column(name = "DEPENDENCY_YN")
    private String dependencyYn;

    @Column(name = "FORMAT_SEQ_NUM")
    private Integer formatSeqNum;

    @Column(name = "REJECTED_YN")
    private String rejectedYn;

    @Column(name = "REJECTED_BY_USER")
    private String rejectedByUser;

    @Column(name = "REJECTED_DATETIME")
    private Date rejectedDatetime;

    @Column(name = "REJECTED_REASON")
    private String rejectedReason;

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

    @Column(name = "ORDER_LINE_DISCR_MSR_UNIT")
    private String orderLineDiscrMsrUnit;

    @Column(name = "ORDER_LINE_FREQ_DAY")
    private Integer orderLineFreqDay;

    @Column(name = "ADMIN_WEEK")
    private String adminWeek;

    @Column(name = "ADMIN_MONTH")
    private String adminMonth;

    @Column(name = "ORDER_LINE_FLD_VALUE_FREE_FMT")
    private String orderLineFldValueFreeFmt;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;
}
