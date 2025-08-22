package com.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrinterDriverDTO {

    private String sessionId;
    private String addDateTime;
    private String printerDriver;
    private String printerName;
    private String destPortName;
    private Integer numOfPages;
    private String errorText;
}
