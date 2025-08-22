package com.testbase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class TestResultDTO {

    private String groupTestcode;
    private String groupTestDescription;
    private String testCode;
    private String testDescription;
    private String testUnits;
    private String reportRange;
    private String criticalRange;
    private String releasedById;
    private String releasedDate;
    private String releasedTime;
    private String intervalDescription;
    private String groupStatus;
    private String intervalTestYn;

}
