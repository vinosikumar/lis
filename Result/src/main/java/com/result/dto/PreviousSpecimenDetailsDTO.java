package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreviousSpecimenDetailsDTO {

    private String previousSpecimen;
    private Object previousSpecimenRegisteredDate;

}