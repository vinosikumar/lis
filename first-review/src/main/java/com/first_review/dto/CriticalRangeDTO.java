package com.first_review.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CriticalRangeDTO {
    private Double lowValueCritical;
    private Double highValueCritical;
    private String criticalRangeYn;
}
