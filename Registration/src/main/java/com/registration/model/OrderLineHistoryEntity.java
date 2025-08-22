package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * Entity class representing the OR_ORDER_LINE_HIS_VW view.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_LINE_HIS_VW")
public class OrderLineHistoryEntity {

    @Id
    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "ORDER_LINE_NUM")
    private Long orderLineNum;

    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "PRIORITY")
    private String priority;

    @Column(name = "START_DATE_TIME")
    private Date startDateTime;

    @Column(name = "ITEM_NARRATION")
    private String itemNarration;

    @Column(name = "BILL_YN")
    private String bill;

    @Column(name = "BILLED_YN")
    private String billed;

    @Column(name = "ACCESSION_NUM")
    private String accessionNum;

    @Column(name = "ACCESSION_LINE_NUM")
    private Long accessionLineNum;

    @Column(name = "ORDER_LINE_STATUS")
    private String orderLineStatus;

    @Column(name = "RESULT_LINE_STATUS")
    private String resultLineStatus;

    @Column(name = "LINE_FIELDS_DISPLAY_TEXT")
    private String lineFieldsDisplayText;

    @Column(name = "CHILD_ORDER_YN")
    private String childOrder;

    @Column(name = "PARENT_ORDER_ID")
    private String parentOrderId;

    @Column(name = "PARENT_ORDER_LINE_NUM")
    private Long parentOrderLineNum;

    @Column(name = "ORD_PRACT_ID")
    private String ordPractId;

    @Column(name = "CAN_LINE_REASON")
    private String canLineReason;

    @Column(name = "CAN_PRACT_ID")
    private String canPractId;

    @Column(name = "CAN_DATE_TIME")
    private Date canDateTime;

    @Column(name = "ORDER_QTY")
    private Long orderQty;

    @Column(name = "ORDER_UOM")
    private String orderUom;
}
