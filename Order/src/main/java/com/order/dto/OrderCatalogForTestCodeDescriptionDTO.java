package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogForTestCodeDescriptionDTO {

    private int roPeriod;
    private String roUnits;
    private String action;
    private String deptOnlyYn;
    private String orderCatalogBillYn;

}
