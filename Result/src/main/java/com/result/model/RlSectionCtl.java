package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_SECTION_CTL")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlSectionCtl {

	@Id
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
	private String operatingFacilityId;

	@Column(name = "SECTION_CODE", length = 2)
	private String sectionCode;

	@Column(name = "CONTACT_PERSON", length = 40)
	private String contactPerson;

	@Column(name = "TEL_NUM", length = 30)
	private String telNum;

	@Column(name = "CURR_REQUEST_COUNT", precision = 3, scale = 0)
	private Integer currRequestCount;

	@Column(name = "VERIFY_REQUEST_YN", length = 1)
	private String verifyRequestYn;

	@Column(name = "MAX_NO_OF_REQUESTS", precision = 3, scale = 0)
	private Integer maxNoOfRequests;

	@Column(name = "DISPLAY_MARKERS_YN", length = 1)
	private String displayMarkersYn;

	@Column(name = "REVIEW_RESULT_YN", length = 1)
	private String reviewResultYn;

	@Column(name = "CRITICAL_OPTION", length = 1)
	private String criticalOption;

	@Column(name = "SERVICE_CODE", length = 4)
	private String serviceCode;

	@Column(name = "EDITOR_TEXTUAL_RESULT_YN", length = 1)
	private String editorTextualResultYn;

	@Column(name = "AUDIT_TRAIL_YN", length = 1)
	private String auditTrailYn;

	@Column(name = "PRINT_RESULT_AT_SECTION_YN", length = 1)
	private String printResultAtSectionYn;

	@Column(name = "PRINTER_FOR_URGENT_YN", length = 1)
	private String printerForUrgentYn;

	@Column(name = "LABEL_GEN_DIRECT_REGN_YN", length = 1)
	private String labelGenDirectRegnYn;

	@Column(name = "DEFAULT_SPECIMEN_NO", precision = 20, scale = 0)
	private Long defaultSpecimenNo;

	@Column(name = "NEXT_SPECIMEN_NO", precision = 20, scale = 0)
	private Long nextSpecimenNo;

	@Column(name = "LAST_NUM_DATE_TIME")
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastNumDateTime;

	@Column(name = "REPORT_ONLY_ON_COMP_YN", length = 1)
	private String reportOnlyOnCompYn;

	@Column(name = "PRINT_PREV_RESULTS_YN", length = 1)
	private String printPrevResultsYn;

	@Column(name = "TEST_REQUESTED_YN", length = 1)
	private String testRequestedYn;

	@Column(name = "REQUEST_SLIP_YN", length = 1)
	private String requestSlipYn;

	@Column(name = "CATEGORY_USED_YN", length = 1)
	private String categoryUsedYn;

	@Column(name = "USE_NAME_ON_REP_FEATURE_YN", length = 1)
	private String useNameOnRepFeatureYn;

	@Column(name = "USER_PRINT_CODE_YN", length = 1)
	private String userPrintCodeYn;

	@Column(name = "MESSAGE_LINE", length = 200)
	private String messageLine;

	@Column(name = "FOOTER_LINE_1", length = 200)
	private String footerLine1;

	@Column(name = "FOOTER_LINE_2", length = 200)
	private String footerLine2;

	@Column(name = "PRINT_URGENT_YN", length = 1)
	private String printUrgentYn;

	@Column(name = "DIFF_COUNT", precision = 4, scale = 0)
	private Integer diffCount;

	@Column(name = "PERF_PHYSICIAN_ID", length = 15)
	private String perfPhysicianId;

	@Column(name = "AUTO_GEN_CATEGORY_YN", length = 1)
	private String autoGenCategoryYn;

	@Column(name = "PRINT_BUILD_CLIN_HIST_YN", length = 1)
	private String printBuildClinHistYn;

	@Column(name = "REPORT_ENTIRE_SPEC_YN", length = 1)
	private String reportEntireSpecYn;

	@Column(name = "DISPOSE_PERIOD", precision = 5, scale = 0)
	private Integer disposePeriod;

	@Column(name = "PRINT_GROSS_TEXT_YN", length = 1)
	private String printGrossTextYn;

	@Column(name = "PRINT_PENDING_FOR_PROFILE_YN", length = 1)
	private String printPendingForProfileYn;

	@Column(name = "LEGEND_FOR_PENDING", length = 40)
	private String legendForPending;

	@Column(name = "ALLOW_TASK_FOR_SLIDES_YN", length = 1)
	private String allowTaskForSlidesYn;

	@Column(name = "RESULT_PRINT_ERROR_ALERT_YN", length = 1)
	private String resultPrintErrorAlertYn;

	@Column(name = "PRINT_DISCH_PAT_RESULT_YN", length = 1)
	private String printDischPatResultYn;

	@Column(name = "PRINT_INPATIENT_YN", length = 1)
	private String printInpatientYn;

	@Column(name = "PRINT_OUTPATIENT_YN", length = 1)
	private String printOutpatientYn;

	@Column(name = "PRINT_REFERRAL_YN", length = 1)
	private String printReferralYn;

	@Column(name = "PRINT_EXTERNAL_YN", length = 1)
	private String printExternalYn;

	@Column(name = "PRINT_EMERGENCY_YN", length = 1)
	private String printEmergencyYn;

	@Column(name = "REP_PRINT_FOR_DISCH_YN", length = 1)
	private String repPrintForDischYn;

	@Column(name = "REP_INPATIENT_YN", length = 1)
	private String repInpatientYn;

	@Column(name = "REP_OUTPATIENT_YN", length = 1)
	private String repOutpatientYn;

	@Column(name = "REP_REFERRAL_YN", length = 1)
	private String repReferralYn;

	@Column(name = "REP_EXTERNAL_YN", length = 1)
	private String repExternalYn;

	@Column(name = "REP_EMERGENCY_YN", length = 1)
	private String repEmergencyYn;

	@Column(name = "FAX_FOR_DISCH_YN", length = 1)
	private String faxForDischYn;

	@Column(name = "FAX_INPATIENT_YN", length = 1)
	private String faxInpatientYn;

	@Column(name = "FAX_OUTPATIENT_YN", length = 1)
	private String faxOutpatientYn;

	@Column(name = "FAX_REFERRAL_YN", length = 1)
	private String faxReferralYn;

	@Column(name = "FAX_EXTERNAL_YN", length = 1)
	private String faxExternalYn;

	@Column(name = "FAX_EMERGENCY_YN", length = 1)
	private String faxEmergencyYn;

	@Column(name = "EMAIL_FOR_DISCH_YN", length = 1)
	private String emailForDischYn;

	@Column(name = "EMAIL_INPATIENT_YN", length = 1)
	private String emailInpatientYn;

	@Column(name = "EMAIL_OUTPATIENT_YN", length = 1)
	private String emailOutpatientYn;

	@Column(name = "EMAIL_REFERRAL_YN", length = 1)
	private String emailReferralYn;

	@Column(name = "EMAIL_EXTERNAL_YN", length = 1)
	private String emailExternalYn;

	@Column(name = "EMAIL_EMERGENCY_YN", length = 1)
	private String emailEmergencyYn;

	@Column(name = "ALLOW_DUPLICATE_TESTS_IN_REGN", length = 1)
	private String allowDuplicateTestsInRegn;

	@Column(name = "CHK_UNIQ_SPEC_TYPE_IN_REGN_YN", length = 1)
	private String chkUniqSpecTypeInRegnYn;

	@Column(name = "PRINT_MODIFIED_RESULTS_YN", length = 1)
	private String printModifiedResultsYn;

	@Column(name = "PRINT_LEGENDS_FOR_RESULT_YN", length = 1)
	private String printLegendsForResultYn;

	@Column(name = "PRINT_NUM_RESULT_TITLE_YN", length = 1)
	private String printNumResultTitleYn;

	@Column(name = "TITLE_FOR_TEST", length = 50)
	private String titleForTest;

	@Column(name = "TITLE_FOR_NUM_RESULT", length = 50)
	private String titleForNumResult;

	@Column(name = "TITLE_FOR_TEST_UNITS", length = 50)
	private String titleForTestUnits;

	@Column(name = "TITLE_FOR_RANGE_IND", length = 50)
	private String titleForRangeInd;

	@Column(name = "TITLE_FOR_RESULT_RANGE", length = 50)
	private String titleForResultRange;

	@Column(name = "LEGEND_FOR_PRE_RESULT", length = 100)
	private String legendForPreResult;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "PRINT_SPEC_LABEL_ALWAYS", length = 1)
	private String printSpecLabelAlways;

	@Column(name = "ADDED_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
	private String modifiedFacilityId;

	@Column(name = "FOOTER_LINE_3", length = 200)
	private String footerLine3;

	@Column(name = "IMAGE_FILE_HOME_IDR", length = 500)
	private String imageFileHomeIdr;

	@Column(name = "IMAGE_PRINT_IND", length = 2)
	private String imagePrintInd;

	@Column(name = "USERID_FOR_RESULT_AUTO_RELEASE", length = 50)
	private String userIdForResultAutoRelease;

	@Column(name = "DEPT_LOCATION", length = 45)
	private String deptLocation;

	@Column(name = "PRINT_TEST_METHOD_YN", length = 1)
	private String printTestMethodYn;

	@Column(name = "PRINT_NOTIFY_TEXT_YN", length = 1)
	private String printNotifyTextYn;

	@Column(name = "RESTRICT_GROSS_SAMPLE_CONS_YN", length = 1)
	private String restrictGrossSampleConsYn;

	@Column(name = "NOTIFY_TEXT_TO_CA_YN", length = 1)
	private String notifyTextToCaYn;

	@Column(name = "SPECIMEN_LOCK_YN", length = 1)
	private String specimenLockYn;

	@Column(name = "ENABLE_SLIDE_IMG_YN", length = 1)
	private String enableSlideImgYn;

	@Column(name = "TAT_CUTOFF_PERCENT", precision = 2, scale = 0)
	private Integer tatCutoffPercent;

	@Column(name = "ORDERING_PRACTITIONER_YN", length = 1)
	private String orderingPractitionerYn;

	@Column(name = "ATTENDING_PRACTITIONER_YN", length = 1)
	private String attendingPractitionerYn;

	@Column(name = "ADMITTING_PRACTITIONER_YN", length = 1)
	private String admittingPractitionerYn;

	@Column(name = "AUTO_COPY_GROSS_TEXT", length = 1)
	private String autoCopyGrossText;

	@Column(name = "INCLUDE_SAMPLE_CATEGORY", length = 1)
	private String includeSampleCategory;

	@Column(name = "AUTO_COMP_SPEC_ORDER", length = 1)
	private String autoCompSpecOrder;

	@Column(name = "EMAIL_REJECTED_SPEC_TEST", length = 1)
	private String emailRejectedSpecTest;

	@Column(name = "PRINT_UNIT_LABEL", length = 1)
	private String printUnitLabel;

	@Column(name = "NOTIFI_FREQ_FOR_ENC")
	private Long notifiFreqForEnc;

}
