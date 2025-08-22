package com.first_review.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntervalTestSpecimenDto {
    private Long specimenNo;
    private Long intervalTestSpecimenNo;
    private String status;
    private String testCode;
    private String groupTestCode;
}
