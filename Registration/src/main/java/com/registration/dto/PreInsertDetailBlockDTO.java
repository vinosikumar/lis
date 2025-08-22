package com.registration.dto;

import com.registration.model.RlRequestDetail;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class PreInsertDetailBlockDTO {

    private LocalDateTime processDate;
    private int numOrderedTests;
    private int numValidTests;
    private String cancelledYn;
    private String cancelCode;
    private String cancelledReason;
    private String specimenNo;
    private String sectionCode;
    private String patientId;
    private String printYn;
    private Integer maxDtlLineNo;
    private String orderTestYn;
    private Integer orderLineNo;
    private Integer lineNo;
    private String testAttributeForOrder;
    private String billTestYn;
    private String perfPhysicianId;
    private String groupTestYn;
    private String referredTestYn;
    private String includeSuspendTestYn;
    private String billYn;
    private String billedYn;
    private String servPanelInd;
    private String blngServCode;
}
