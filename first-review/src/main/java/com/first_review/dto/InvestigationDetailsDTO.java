package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestigationDetailsDTO {

    private List<InvestigationDTO> investigationDetailsList;
    private List<PreviousSpecimenDetailsDTO> specimenDetailsList;
    private boolean enableDisableModify;

}