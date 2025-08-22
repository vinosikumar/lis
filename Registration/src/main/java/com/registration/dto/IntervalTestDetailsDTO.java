package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntervalTestDetailsDTO {
    private String description;
    private Long specimenNo;
    private String testCode;
    private String groupTestCode;
    private String durationUnit;
    private Long durationForNextSpecs;
    private LocalDateTime specimenCollectDateTime;
    private int seqNo;
}
