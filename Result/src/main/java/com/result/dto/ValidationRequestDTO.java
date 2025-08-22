package com.result.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.result.constant.Variables;
import com.result.model.RlRequestHeader;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidationRequestDTO {

    private String patientId;
    private String sex;
    private String userId;
    private String performSiteCode;
    private String sectionCode;
    private String sourceCode;
    private String nation;
    private String specimenNo;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm", shape = JsonFormat.Shape.STRING)
    private LocalDateTime specimenRegisteredDate;
    private String facilityId;
    private String languageId;
    private String wsNo;
    private String applicationVersion;
    private List<InvestigationResultDTO> listOfTestCodes;
    private String callingFunction;
    private String ruleCode;
    private List<NotifyRecord> notifyRecords;
    private String ruleReviewIndicator;
    @JsonIgnore
    private RlRequestHeader rlRequestHeader;

    /**
     * Filters out all test codes with status 'R' from the list of test codes in the given ValidationRequestDTO.
     *
     * @param validationRequestDTO the DTO containing a list of InvestigationResultDTOs to be filtered.
     *                             After execution, only entries not having status 'R' will remain in the list.
     */
    public void filterRStatus(ValidationRequestDTO validationRequestDTO) {
        List<InvestigationResultDTO> filteredList = validationRequestDTO.getListOfTestCodes().stream()
                .filter(code -> !Variables.R.equals(code.getStatus()))
                .map(code -> {
                    if (code.getNumericPrefix() == null) {
                        code.setNumericPrefix("");
                    }
                    return code;
                })
                .collect(Collectors.toList());
        validationRequestDTO.setListOfTestCodes(filteredList);
    }

}
