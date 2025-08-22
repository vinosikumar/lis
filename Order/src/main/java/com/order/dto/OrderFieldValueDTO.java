package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderFieldValueDTO {
    private String orderFieldMnemonic;
    private String orderFieldValue;
    private String orderLabelText;
    private Integer l1;
    private Integer l2;
    private Integer l3;
    private Integer orderLineNumber;
    private Integer orderSeqNum;
}
