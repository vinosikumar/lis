package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CopyToPrintFlagsDTO {
    private String dfltInCopyToYn;
    private String dfltOpCopyToYn;
    private String dfltRfCopyToYn;
    private String dfltExCopyToYn;
    private String dfltDsCopyToYn;
    private String dfltEmCopyToYn;
    private String dfltCopyToLegend;
}