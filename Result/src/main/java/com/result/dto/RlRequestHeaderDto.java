package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlRequestHeaderDto {
    private String sourceCode;
    private String specRegdDateTime;
    private String patientId;
    private String status;
    private String episodeType;
    private String requestCommentCode1;
    private String requestCommentCode2;
    private String requestCommentCode3;
    private String requestCommentDesc1;
    private String requestCommentDesc2;
    private String requestCommentDesc3;
    private String orderId;
    private String orderTypeCode;
    private String cancelledYn;
    private String categoryCode;
    private String categoryNumber;
    private String categoryYear;
}