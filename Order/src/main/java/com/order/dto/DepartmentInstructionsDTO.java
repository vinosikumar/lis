package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class DepartmentInstructionsDTO {

    private String ORDER_LINE_FIELD_MNEMONIC;
    private String ORDER_LINE_FIELD_VALUE;
    private String ORDER_LINE_LABEL_TEXT;
    private int l_1;
    private int l_2;
    private int l_3;
    private int orderLineNum;




}
