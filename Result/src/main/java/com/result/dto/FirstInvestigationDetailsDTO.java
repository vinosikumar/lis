package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirstInvestigationDetailsDTO {

        private List<FirstInvestigationDTO> firstInvestigationDTOS;
        private List<PreviousSpecimenDetailsDTO> specimenDetailsList;

}
