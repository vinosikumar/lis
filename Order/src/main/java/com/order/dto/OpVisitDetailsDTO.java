package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpVisitDetailsDTO {

    private String physicianId;
    private String clinicCode;
    private Long encounterId;
    private String patientClass;
    private Date visitRegnDateTime;
    private String aeVisitYn;
}
