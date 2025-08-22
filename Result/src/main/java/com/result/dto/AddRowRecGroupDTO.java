package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddRowRecGroupDTO {
	private String recName;
	private String techStatus;
	private String deltaStatus;
	private String qltyStatus;
	private String cmntStatus;
	private String rsltStatus;
	private String pathStatus;
	private String ruleFailedYn;
	private String techReviewYn;
	private String pathReviewYn;
	private String userTechReviewYn;
	private String userPathReviewYn;
	private String ruleCountStatus;
}
