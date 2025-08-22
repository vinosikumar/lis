package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupTestDetailsForUpdatePatientDTO {

    private String testCode;
    private Integer chkForDuplBehindPeriod;

}
