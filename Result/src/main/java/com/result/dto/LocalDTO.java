package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocalDTO {
    private String groupTestCode;
    private String testCode;
    private String numericPrefix;
    private String numericResult;
    private String resultCommentCode1;
    private String resultCommentDesc1;
    private String resultCommentCode2;
    private String resultCommentDesc2;
    private String resultCommentCode3;
    private String resultCommentDesc3;
    private String resultCommentCode4;
    private String resultCommentDesc4;
    private String resultChangedYn;
    private String selectedReleaseTypeInd;
}