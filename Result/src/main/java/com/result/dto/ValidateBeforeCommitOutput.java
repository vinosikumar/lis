package com.result.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ValidateBeforeCommitOutput {
	private ResultChangeOutput resultChangeOutput;
	private String ndHmcYn;
	private String ndInsertNormalReviewYn;
	private String ndInsertTechnicalReview;
	private String ndInsertAbnormalReviewYn;
	private int ndInsertAbn;
	private int ndInsertNor;
	private int ndInsertTech;
	private List<InvestigationResultDTO> investigationList;

}
