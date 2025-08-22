package com.result.model;

import java.time.LocalDateTime;

import com.result.model.compositekeys.RlResultOrganismId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RESULT_ORGANISM")
public class RlResultOrganism {

	@EmbeddedId
	private RlResultOrganismId id;

	@Column(name = "RESULT_COMMENT_CODE")
	private String resultCommentCode;

	@Column(name = "RESULT_COMMENT_DESC")
	private String resultCommentDesc;

	@Column(name = "ANTIBIOTIC_GROUP_CODE")
	private String antibioticGroupCode;

	@Column(name = "HIDE_ORGANISM_YN")
	private String hideOrganismYn;

	@Column(name = "ANATOMY_SITE_CODE")
	private String anatomySiteCode;

	@Column(name = "MODIFY_LOG_SEQ_NO")
	private Long modifyLogSeqNo;

	@Column(name = "QUANTITATION")
	private String quantitation;

	@Column(name = "QUANTITATION_UNIT")
	private String quantitationUnit;

	@Column(name = "MEDIA_TYPE_CODE")
	private String mediaTypeCode;

	@Column(name = "MAX_TEST_LINE_NO")
	private Long maxTestLineNo;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	private LocalDateTime addedDate;

	@Column(name = "MODIFIED_DATE")
	private LocalDateTime modifiedDate;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID")
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID")
	private String modifiedFacilityId;

	@Column(name = "RESULT_RELEASE_TYPE_IND")
	private String resultReleaseTypeInd;

	@Column(name = "SEQ_FOR_DUP_ORG")
	private Integer seqForDupOrg = 1;

	@Column(name = "DATA_LIFE_CYCLE_FLAG")
	private String dataLifeCycleFlag;
}