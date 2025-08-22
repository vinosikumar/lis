package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FindSampleAssignedDTO {

    private String orderLineFieldMnemonic;
    private Integer orderLineNum;
    private Integer orderLineSeqNum;
    private String orderLineFieldValue;

}
