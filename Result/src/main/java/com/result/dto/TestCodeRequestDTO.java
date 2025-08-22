package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodeRequestDTO {
    private String groupCode;
    private String testCode;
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
}
