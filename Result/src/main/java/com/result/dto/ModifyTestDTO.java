package com.result.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class ModifyTestDTO {

    private String testCode;
    private String numericResult;
    private String modifiedCode;
    private String modifiedText;
    private String numericPrefix;


}
