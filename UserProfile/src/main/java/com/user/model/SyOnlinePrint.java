package com.user.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import java.util.Date;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sy_online_Print_Id")
public class SyOnlinePrint {

    @Id
    @Column(name = "MODULE_ID", nullable = false)
    private String moduleId;

    @Column(name = "ONLINE_PRINT_NAME")
    private String onlinePrintName;

    @Column(name = "ONLINE_PRINT_DESC")
    private String onlinePrintDesc;

    @Column(name = "ONLINE_PRINT_DESC_LOC_LANG")
    private String onlinePrintDescLocLang;

    @Column(name = "ONLINE_PRINT_FILE_NAME")
    private String onlinePrintFileName;

    @Column(name = "PRINTER_TYPE")
    private String printerType;

    @Column(name = "PRINT_IMMEDIATE_YN")
    private String printImmediateYn;

    @Column(name = "FACILITY_BASED_YN")
    private String facilityBasedYn;

    @Column(name = "TRANSACTION_BASED_YN")
    private String transactionBasedYn;

    @Column(name = "ALLOW_STATUS_CHANGE")
    private String allowStatusChange;

    @Column(name = "REPORT_CLASS")
    private String reportClass;

    @Column(name = "DFLT_REPORT_MODE")
    private String defaultReportMode;

    @Column(name = "REPORT_TOOL_BM")
    private String reportToolBm;

    @Column(name = "EXECUTABLE_NAME_BM")
    private String executableNameBm;

    @Column(name = "DFLT_FILE_FORMAT_BM")
    private String defaultFileFormatBm;

    @Column(name = "REPORT_TOOL_CH")
    private String reportToolCh;

    @Column(name = "EXECUTABLE_NAME_CH")
    private String executableNameCh;

    @Column(name = "DFLT_FILE_FORMAT_CH")
    private String defaultFileFormatCh;

    @Column(name = "GEN_FILE_YN")
    private String genFileYn;

    @Column(name = "REPORT_GROUP_ID")
    private String reportGroupId;

    @Column(name = "EXECUTION_MODE")
    private String executionMode;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "SEND_BY_FAX_YN")
    private String sendByFaxYn;

    @Column(name = "SEND_BY_MAIL_YN")
    private String sendByMailYn;

    @Column(name = "INTERNAL_REQUEST_ROUTING")
    private String internalRequestRouting;

    @Column(name = "EMAIL_SUBJECT")
    private String emailSubject;

    @Column(name = "EMAIL_SALUTATION")
    private String emailSalutation;

    @Column(name = "EMAIL_BODY")
    private String emailBody;

    @Column(name = "EMAIL_FOOTER")
    private String emailFooter;

    @Column(name = "DISPATCH_MODE")
    private String dispatchMode;

    @Column(name = "BATCH_FILE_NAME")
    private String batchFileName;
}
