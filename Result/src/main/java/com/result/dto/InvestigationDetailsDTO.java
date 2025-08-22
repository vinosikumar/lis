package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestigationDetailsDTO {

    private List<InvestigationDTO> investigationDetailsList;
    private List<PreviousSpecimenDetailsDTO> specimenDetailsList;
    private Map<String, Object> alertBoxMap;
    private boolean enableDisableModify;
    private boolean enableDisablePatientChart;
    private boolean computeButtonRedIndicator;
    private String remarkText;
    private boolean attachImageYn;

}