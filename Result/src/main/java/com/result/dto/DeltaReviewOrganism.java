package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeltaReviewOrganism {

    private String organismCode;
    private String antibioticCode;
    private String sensitivityInd;
    private String groupTestCode;
    private String testCode;

}
