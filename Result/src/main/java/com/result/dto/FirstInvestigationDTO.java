package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirstInvestigationDTO {

        private String groupCode;
        private String group;
        private String test;
        private String previousResult;
        private String previousNumeric;
        private String previousSpecimen;
        private String previousSpecimenRegistered;
        private String numericResult;
        private String numericPrefix;
        private String commentResult;
        private String highLowInd;
        private String ageRangeHighLowInd;
        private String addWork;
        private String hc;
        private String facility;
        private Map<String, String> statusWithFailedIn;
        private String techStatus;
        private String deltaStatus;
        private String qltyStatus;
        private String cmntStatus;
        private String pathStatus;
        private String rsltStatus;
        private String ruleStatus;
        private String specRuleStatus;
        private String colorCodeForTest;
        private String colorCodeForNumResult;
        private String colorCodeForTestReferredOut;
        private String colorCodeForGroupTest;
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
        private String groupStatus;
}
