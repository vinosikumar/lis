package com.result.dto;

import lombok.Data;

@Data
public class CheckSpecRuleRequest {
	// Detail block fields
	private String detailStatus; // :detailblk.status
	private String ndSpecRuleReviewYn; // :detailblk.nd_spec_rule_review_yn
	private String ndSpecRulePathReviewYn; // :detailblk.nd_spec_rule_path_review_yn
	private String specRuleStatus; // :detailblk.spec_rule_status (to be updated)
	private String testCode; // :detailblk.test_code

	// Mirror values to be updated
	private String ndInsertTechnicalReviewYn; // :ND_INSERT_TECHNICAL_REVIEW_YN (to be updated)
	private int mirrorNdInsertTech; // :mirror.nd_insert_tech (to be updated)
	private int mirrorNdSpecRuleFailedCount; // :mirror.ND_SPEC_RULE_FAILED_COUNT (to be updated)
}
