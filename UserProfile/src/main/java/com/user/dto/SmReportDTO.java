package com.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmReportDTO {

    private String moduleId;
    private String reportId;
    private String reportDesc;
    private String reportClass;
    private String dfltReportMode;
    private String reportToolBm;
    private String executableNameBm;
    private String reportToolCh;
    private String executableNameCh;
    private String genFileYn;
    private String dfltFileFormatBm;
    private String dfltFileFormatCh;
    private String statusChangeYn;
    private String transactionBasedYn;
    private String internalRequestYn;
    private String facilityBasedYn;
    private String reportGroupId;
    private String executionMode;
    private String onlinePrintFileName;
    private String printerType;
    private String sendByFaxYn;
    private String sendByMailYn;
    private String internalRequestRouting;
    private String dispatchMode;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String emailSubject;
    private String emailSalutation;
    private String emailBody;
    private String emailFooter;
    private String acceptAdhocEmailIdYn;
    private String attachmentRequiredYn;
    private String batchFileName;
    private String legendKey;
    private String printLanguageId;
    private Date effFromDate;
    private Date effToDate;
    private String initLanguageParamYn;
    private String debugYn;

}

