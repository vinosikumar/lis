package com.acknowledge.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;
@Data
@RequiredArgsConstructor
public class TestResultDTO {

    private String facilityId;
    private String specimenNo;
    private String patientId;
    private String testCode;
    private String groupTestCode;
    private String sectionCode;
    private Integer groupSeqNo;
    private Integer testSeqNo;
    private String resultCommentCode1;
    private String resultCommentDesc1;
    private String resultCommentCode2;
    private String resultCommentDesc2;
    private String resultCommentCode3;
    private String resultCommentDesc3;
    private String resultCommentCode4;
    private String resultCommentDesc4;
    private String numericResult;
    private String numericPrefix;
    private String addedById;
    private String modifiedById;
    private Date addedDate;
    private Date modifiedDate;
    private String status;
    private String cancelledYn;
    private String hideTestYn;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String donorSpecimenYn;
    private String subSectionCode;
    private String subSectionCodeInd;

}

