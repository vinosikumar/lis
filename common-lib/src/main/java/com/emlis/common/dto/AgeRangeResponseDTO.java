package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AgeRangeResponseDTO {

    private Double lowValue;
    private Double highValue;
    private String status;
}
