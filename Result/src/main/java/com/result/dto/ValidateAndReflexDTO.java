package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidateAndReflexDTO {

    private List<Map<String, Object>> reflexTestsRgList;
    private List<Map<String, Object>> validateTestRgList;
    private List<Map<String, Object>> ruleRgList;
    private List<Map<String, Object>> checkResultStatusRgList;
    private List<InvestigationResultDTO> listOfTestCodes;
}
