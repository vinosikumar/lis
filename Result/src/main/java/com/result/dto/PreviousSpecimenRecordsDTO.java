package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreviousSpecimenRecordsDTO {

    private String specimenNo;
    private String previousSpecimenRegisteredDate;
    private Map<String, Object> previousRecords;

}