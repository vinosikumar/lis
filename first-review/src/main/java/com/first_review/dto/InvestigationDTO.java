package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestigationDTO {

    private String groupCode;
    private String group;
    private String test;
    private String previousResult;
    private String previousNumeric;
    private String previousSpecimen;
    private String previousSpecimenRegistered;
    private String addWork;
    private String hc;
    private String colorCodeForGroup;
    private String colorCodeForTest;
    private String colorCodeForNumResult;
    private String completedNumericResultHighLowInd;
    private String completedNumericResult;
    private String completedNumericPrefix;
    private String colorCodeForTestReferredOut;
    private String status;
    private String numericPrefix;
    private String numericResult;
    private String resultCommentCode1;
    private String resultCommentCode2;
    private String resultCommentCode3;
    private String resultCommentCode4;
    private String resultCommentDesc1;
    private String resultCommentDesc2;
    private String resultCommentDesc3;
    private String resultCommentDesc4;
    private String releaseBy;
    private String resultCommentCriticalCheck;
    private String techStatus;
    private String deltaStatus;
    private String qltyStatus;
    private String cmntStatus;
    private String rsltStatus;
    private String ruleStatus;
    private String specRuleStatus;
    private String pathStatus;

}
