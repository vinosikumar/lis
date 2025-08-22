package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreviousTabDTO {

    private String facilityName;
    private List<PreviousResultDTO> previousResultDTOS;
}
