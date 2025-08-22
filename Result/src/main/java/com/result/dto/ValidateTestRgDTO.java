package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidateTestRgDTO {

    private String specimenNo;
    private String patientId;
    private String groupTestCode;
    private String testCode;
    private String techStatus;
    private String deltaStatus;
    private String qualityStatus;
    private String commentStatus;
    private String resultStatus;
    private String pathStatus;
    private String ruleFailedYn;
    private String techReviewYn;
    private String pathReviewYn;
    private String userTechReviewYn;
    private String userPathReviewYn;
    private String ruleCountStatus;
    private String techReviewFailed;
    private String pathReviewFailed;
    private String userTechReviewFailed;
    private String userPathReviewFailed;
    private String userId;

}
