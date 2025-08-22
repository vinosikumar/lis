package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCatalogRequestDTO {
	private String moduleId;
	private String itemCode;
	private String episodeType;
}
