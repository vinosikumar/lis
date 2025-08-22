package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClinicalDescDTO {
    private String longDesc;
    private String clinicalText;
    private String status;
}