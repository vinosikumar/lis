package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewReflexReviewHdrDTO {
    private String specimenNo;
    private String userId;
    private String functionName;
    private String currentDate;
    private String patientId;
    private String groupTestCode;
    private String testCode;
    private String markedForTechReview;
    private String markedForPathReview;
}
