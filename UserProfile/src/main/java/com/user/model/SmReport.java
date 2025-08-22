package com.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SM_REPORT")
public class SmReport {

    @Id
    @Column(name = "MODULE_ID")
    private String moduleId;

    @Column(name = "REPORT_ID")
    private String reportId;

    @Column(name = "REPORT_DESC")
    private String reportDesc;

    @Column(name = "REPORT_CLASS")
    private String reportClass;

    @Column(name = "DFLT_REPORT_MODE")
    private String dfltReportMode;

    @Column(name = "REPORT_TOOL_BM")
    private String reportToolBm;

    @Column(name = "EXECUTABLE_NAME_BM")
    private String executableNameBm;

    @Column(name = "REPORT_TOOL_CH")
    private String reportToolCh;

    @Column(name = "EXECUTABLE_NAME_CH")
    private String executableNameCh;

    @Column(name = "GEN_FILE_YN")
    private String genFileYn;

    @Column(name = "DFLT_FILE_FORMAT_BM")
    private String dfltFileFormatBm;

    @Column(name = "DFLT_FILE_FORMAT_CH")
    private String dfltFileFormatCh;

    @Column(name = "STATUS_CHANGE_YN")
    private String statusChangeYn;

    @Column(name = "TRANSACTION_BASED_YN")
    private String transactionBasedYn;

    @Column(name = "INTERNAL_REQUEST_YN")
    private String internalRequestYn;

    @Column(name = "FACILITY_BASED_YN")
    private String facilityBasedYn;

    @Column(name = "REPORT_GROUP_ID")
    private String reportGroupId;

    @Column(name = "EXECUTION_MODE")
    private String executionMode;

    @Column(name = "ONLINE_PRINT_FILE_NAME")
    private String onlinePrintFileName;

    @Column(name = "PRINTER_TYPE")
    private String printerType;

    @Column(name = "SEND_BY_FAX_YN")
    private String sendByFaxYn;

    @Column(name = "SEND_BY_MAIL_YN")
    private String sendByMailYn;

    @Column(name = "INTERNAL_REQUEST_ROUTING")
    private String internalRequestRouting;

    @Column(name = "DISPATCH_MODE")
    private String dispatchMode;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "EMAIL_SUBJECT")
    private String emailSubject;

    @Column(name = "EMAIL_SALUTATION")
    private String emailSalutation;

    @Column(name = "EMAIL_BODY")
    private String emailBody;

    @Column(name = "EMAIL_FOOTER")
    private String emailFooter;

    @Column(name = "ACCEPT_ADHOC_EMAILID_YN")
    private String acceptAdhocEmailIdYn;

    @Column(name = "ATTACHMENT_REQUIRED_YN")
    private String attachmentRequiredYn;

    @Column(name = "BATCH_FILE_NAME")
    private String batchFileName;

    @Column(name = "LEGEND_KEY")
    private String legendKey;

    @Column(name = "PRINT_LANGUAGE_ID")
    private String printLanguageId;

    @Temporal(TemporalType.DATE)
    @Column(name = "EFF_FROM_DATE")
    private Date effFromDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "EFF_TO_DATE")
    private Date effToDate;

    @Column(name = "INIT_LANGUAGE_PARAM_YN")
    private String initLanguageParamYn;

    @Column(name = "DEBUG_YN")
    private String debugYn;
}
