package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultCommentDTO {

    private String resultCommentCode2;
    private String resultCommentCode3;
    private String resultCommentCode4;
    private String resultCommentDesc2;
    private String resultCommentDesc3;
    private String resultCommentDesc4;
    private String specimenNo;
    private String testCode;


}
