package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InfectionControlDTO {
	private Integer organismCount;
	private String organismCode;
	private String antibioticCode;
	private String sensitivityInd;
	private Integer infectDuration;
	private String sourceCode;
	private String sourceType;
}