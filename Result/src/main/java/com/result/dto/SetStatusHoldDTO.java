package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SetStatusHoldDTO {

    private String resultStatus;
    private String testCode;
    private String billTestYn;
    private String billedYn;
    private String cancelledYn;
    private String testAttributeForOrder;
    private Integer lineNo;
    private Integer orderLineNo;

}
