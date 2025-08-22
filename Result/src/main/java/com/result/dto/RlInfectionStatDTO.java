package com.result.dto;

import java.time.LocalDate;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlInfectionStatDTO {
	private String patientId;
	private String specimenNo;
	private LocalDate organismReportDate;
	private String rowId;
}
