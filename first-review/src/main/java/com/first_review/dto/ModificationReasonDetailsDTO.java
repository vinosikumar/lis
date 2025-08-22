package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor

public class ModificationReasonDetailsDTO {

    private String longDesc;
    private String reasonCode;
    private String printYn;
}
