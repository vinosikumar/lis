package com.result.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BillingInterfaceCheckDto {
    private String blInstalled;
    private String blInterfaced;
    private String errorFlag;
    private String errorMsg;
}
