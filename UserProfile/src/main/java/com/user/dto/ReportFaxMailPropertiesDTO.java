package com.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportFaxMailPropertiesDTO {
    private String sendByFaxYn;
    private String sendByMailYn;
    private String internalRequestRouting;
    private String errorText;
    private String sendByFax;
    private String sendByMail;

}
