package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetRuleSetupDTO {

    private String tecRevYn;
    private String pathRevType;
    private String orderTestsYn;
    private String found;
    private String userMarkerCode;
    private String longDesc;

}
