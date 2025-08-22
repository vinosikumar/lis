package com.registration.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;


@Data
@RequiredArgsConstructor
public class RequestHeaderDTO {
    private String operatingFacilityId;
    private Integer specimenNo;
    private String patientId;
    private String sectionCode;
    private Integer encounterId;
    private String patientClass;
    private String episodeType;
    private Integer episodeNo;
    private Integer tfrVisitNo;
    private String sourceType;
    private String sourceCode;
    private String consultantCode;
    private String wardCode;
    private String roomNum;
    private String bedNum;
    private LocalDateTime specColltdDateTime;
    private LocalDateTime specRecdDateTime;
    private LocalDateTime specRegdDateTime;
    private String specimenTypeCode;
    private String entireSpecCancel;
    private String urgentIndicator;
    private String requestCommentCode1;
    private String requestCommentDesc1;
    private String requestCommentCode2;
    private String requestCommentDesc2;
    private String requestCommentCode3;
    private String requestCommentDesc3;
    private String telNum;
    private String extraCopiesTo;
    private Integer noOfSlides;
    private String requestCheck;
    private Integer refSpecimenNo;
    private String orderTypeCode;
    private String orderId;
    private String orderedFacilityId;
    private Integer maxDtlLineNo;
    private String bedClassCode;
    private String bill;
    private String billSampleTask;
    private String chrgPatOrExtl;
    private String cancelled;
    private String cancelledReason;
    private String cancelCode;
    private String invoiced;
    private String docTypeCode;
    private Integer docNum;
    private Integer amountPaid;
    private String verifiedById;
    private Date verifiedDate;
    private String resultsSent;
    private String releasedById;
    private Date releasedDate;
    private Date resultPrintedDate;
    private String assignTo;
    private Date assignDateTime;
    private String categoryCode;
    private String categoryYear;
    private String categorumber;
    private String performSiteCode;
    private String orderingDoctorName;
    private String donorSpecimen;
    private Date canDateTime;
    private String cancelledById;
    private Integer nextTransSeqNo;
    private String customerTypeInd;
    private String customerCode;
    private String disposed;
    private String disposedBy;
    private Date disposedDate;
    private String extOrder;
    private String extOrderId;
    private String extOrderTypeCode;
    private String specimenTypeCodeInitial;
    private String addedById;
    private String modifiedById;
    private Date addedDate;
    private Date modifiedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String status;
    private String anatomyUserMarkerCode;
    private String categoryLink;
    private String priority;
    private String reportingFacilityId;
    private String reportingPathologistId;
    private String assignPathoRemarks;
    private Date assignDate;
    private String assignById;
    private String dataLifeCycleFlag;




}

