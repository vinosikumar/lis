package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_TEST_CODE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlTestCode {

	@Id
	@Column(name = "TEST_CODE", length = 10, nullable = false)
	private String testCode;

	@Column(name = "LONG_DESC", length = 40)
	private String longDesc;

	@Column(name = "SHORT_DESC", length = 15)
	private String shortDesc;

	@Column(name = "SECTION_CODE", length = 1, nullable = false)
	private String sectionCode;

	@Column(name = "SEQ_NO")
	private Integer seqNo;

	@Column(name = "NUMERIC_RESULT_YN", length = 1)
	private String numericResultYn;

	@Column(name = "TEST_UNITS", length = 10)
	private String testUnits;

	@Column(name = "NO_OF_DECIMALS")
	private Integer noOfDecimals;

	@Column(name = "SIGNIFICANT_DIGIT")
	private Integer significantDigit;

	@Column(name = "TECH_REVIEW_YN", length = 1)
	private String techReviewYn;

	@Column(name = "TECH_PATH_REVIEW_YN", length = 1)
	private String techPathReviewYn;

	@Column(name = "LOW_VALUE_TECHNICIAN")
	private Double lowValueTechnician;

	@Column(name = "HIGH_VALUE_TECHNICIAN")
	private Double highValueTechnician;

	@Column(name = "COMMENT_REVIEW_YN", length = 1)
	private String commentReviewYn;

	@Column(name = "DELTA_CHECK_YN", length = 1)
	private String deltaCheckYn;

	@Column(name = "DELTA_PERCENTAGE")
	private Double deltaPercentage;

	@Column(name = "QLTY_REVIEW_YN", length = 1)
	private String qltyReviewYn;

	@Column(name = "QLTY_VALIDITY_PERIOD")
	private Integer qltyValidityPeriod;

	@Column(name = "QLTY_VAL_PERIOD_UNITS", length = 3)
	private String qltyValPeriodUnits;

	@Column(name = "LOW_VALUE_NORMAL")
	private Double lowValueNormal;

	@Column(name = "HIGH_VALUE_NORMAL")
	private Double highValueNormal;

	@Column(name = "AGE_SEX_RANGE_YN", length = 1)
	private String ageSexRangeYn;

	@Column(name = "LOW_VALUE_CRITICAL")
	private Double lowValueCritical;

	@Column(name = "HIGH_VALUE_CRITICAL")
	private Double highValueCritical;

	@Column(name = "CRITICAL_RANGE_YN", length = 1)
	private String criticalRangeYn;

	@Column(name = "REF_RANGE_COMMENT", length = 1000)
	private String refRangeComment;

	@Column(name = "RESULT_NAME_TEXT", length = 10)
	private String resultNameText;

	@Column(name = "SPECIMEN_TYPE_CODE", length = 4)
	private String specimenTypeCode;

	@Column(name = "TEXT_BLOCK_YN", length = 1)
	private String textBlockYn;

	@Column(name = "STATISTICS_YN", length = 1)
	private String statisticsYn;

	@Column(name = "WORK_UNITS")
	private Integer workUnits;

	@Column(name = "TEST_NOTES", length = 2000)
	private String testNotes;

	@Column(name = "STATUS", length = 1)
	private String status;

	@Column(name = "TEST_METHOD", length = 50)
	private String testMethod;

	@Column(name = "NOTE_TYPE", length = 6)
	private String noteType;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;
	
	@Column(name = "PROFILE_YN", length = 1, nullable = false)
	private String profileYn;
	
	@Column(name = "ORDER_CATALOG_CODE")
	private String orderCatalogCode;
	
	@Column(name = "GROUP_TEST_YN", length = 15)
	private String groupTestYn;
	
	@Column(name = "INHIBIT_REPORT_YN", length = 15)
	private String inhibitReportYn;

	@Column(name = "FUNCTION_YN")
	private String function;

	@Column(name = "ROUND_DECIMAL_YN")
	private String roundDecimal;

	@Column(name = "ESSENTIAL_YN")
	private String essential;

	@Column(name = "PATIENT_MARKER_YN")
	private String patientMarker;

	@Column(name = "PRELIMINARY_RELEASE_YN")
	private String preliminaryRelease;

	@Column(name = "PRELIMINARY_RELEASE_IND")
	private String preliminaryReleaseInd;

	@Column(name = "PATH_REVIEW_YN")
	private String pathReview;

	@Column(name = "DELTA_PATH_REVIEW_YN")
	private String deltaPathReview;

	@Column(name = "DELTA_ORG_PATH_REVIEW_YN")
	private String deltaOrgPathReview;

	@Column(name = "DELTA_COMM_PATH_REVIEW_YN")
	private String deltaCommPathReview;

	@Column(name = "QLTY_PATH_REVIEW_YN")
	private String qltyPathReview;

	@Column(name = "COMMENT_PATH_REVIEW_YN")
	private String commentPathReview;

	@Column(name = "RESULT_COMMENT_PATH_REVIEW_YN")
	private String resultCommentPathReview;

	@Column(name = "DERIVE_RESULT_YN")
	private String deriveResult;

}
