package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineDetail {
    private Long orderLineNum;
    private String catalogCode;
    private String billedYn;
    private Long orderQty;
    private String orderUom;
}