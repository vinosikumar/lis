package com.order.dto;

import lombok.Data;

/**
 * DTO for transferring order line history data.
 */
@Data
public class OrderLineHistoryDTO {

    private String orderId;
    private String orderTypeCode;
    private Long orderLineNum;
    private String orderCatalogCode;
    private String priority;
    private String startDateTime;
    private String itemNarration;
    private String bill;
    private String billed;
    private String accessionNum;
    private Long accessionLineNum;
    private String orderLineStatus;
    private String resultLineStatus;
    private String lineFieldsDisplayText;
    private String childOrder;
    private String parentOrderId;
    private Long parentOrderLineNum;
    private String ordPractId;
    private String canLineReason;
    private String canPractId;
    private String canDateTime;
    private Long orderQty;
    private String orderUom;

}
