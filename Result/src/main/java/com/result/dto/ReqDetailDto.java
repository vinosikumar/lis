package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReqDetailDto {
	private int recNum;
	private String groupTestCode;
	private String testCode;
	private String status;
}
