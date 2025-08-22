package com.result.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "OR_ORDER_LINE_HIS_VW")
@Data
public class OrderLineHisVw {

    @Id
    @Column(name = "ORDER_LINE_NUM")
    private Integer orderLineNum;

    @Column(name = "ORDER_ID", length = 15)
    private String orderId;

    @Column(name = "ORDER_TYPE_CODE", length = 4)
    private String orderTypeCode;

    @Column(name = "ORDER_CATALOG_CODE", length = 20)
    private String orderCatalogCode;

    @Column(name = "PRIORITY", length = 1)
    private String priority;

    @Column(name = "START_DATE_TIME")
    private Date startDateTime;

    @Column(name = "ITEM_NARRATION", length = 500)
    private String itemNarration;

    @Column(name = "BILL_YN", length = 1)
    private String billYn;

    @Column(name = "BILLED_YN", length = 1)
    private String billedYn;

    @Column(name = "ACCESSION_NUM", length = 32)
    private String accessionNum;

    @Column(name = "ACCESSION_LINE_NUM")
    private Integer accessionLineNum;

    @Column(name = "ORDER_LINE_STATUS", length = 2)
    private String orderLineStatus;

    @Column(name = "RESULT_LINE_STATUS", length = 2)
    private String resultLineStatus;

    @Column(name = "LINE_FIELDS_DISPLAY_TEXT", length = 500)
    private String lineFieldsDisplayText;

    @Column(name = "CHILD_ORDER_YN", length = 1)
    private String childOrderYn;

    @Column(name = "PARENT_ORDER_ID", length = 15)
    private String parentOrderId;

    @Column(name = "PARENT_ORDER_LINE_NUM")
    private Integer parentOrderLineNum;

    @Column(name = "ORD_PRACT_ID", length = 15)
    private String ordPractId;

    @Column(name = "CAN_LINE_REASON", length = 255)
    private String canLineReason;

    @Column(name = "CAN_PRACT_ID", length = 15)
    private String canPractId;

    @Column(name = "CAN_DATE_TIME")
    private Date canDateTime;

    @Column(name = "ORDER_QTY")
    private Integer orderQty;

    @Column(name = "ORDER_UOM", length = 4)
    private String orderUom;
}
