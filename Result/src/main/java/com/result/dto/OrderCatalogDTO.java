package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogDTO {
	private String orderCatalogCode;
	private String shortDesc;
	private String orderCatalogNature;
	private String apptReqdYn;
	private String resultApplicableYn;
	private String resultAuthReqdYn;
	private String groupTestYn;
	private String inhibitReportYn;
	private String deptOnlyYn;
}
