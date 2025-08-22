package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_SECTION_CTL table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_SECTION_CTL")
public class RlSectionCtl {

  @Id
  @Column(name = "OPERATING_FACILITY_ID")
  private String operatingFacilityId;

  @Column(name = "SECTION_CODE")
  private String sectionCode;

  @Column(name = "CONTACT_PERSON")
  private String contactPerson;

  @Column(name = "TEL_NUM")
  private String telNum;

  @Column(name = "CURR_REQUEST_COUNT")
  private Integer currRequestCount;

  @Column(name = "VERIFY_REQUEST_YN")
  private String verifyRequestYn;

  @Column(name = "MAX_NO_OF_REQUESTS")
  private Integer maxNoOfRequests;

  @Column(name = "DISPLAY_MARKERS_YN")
  private String displayMarkersYn;

  @Column(name = "REVIEW_RESULT_YN")
  private String reviewResultYn;

  @Column(name = "CRITICAL_OPTION")
  private String criticalOption;

  @Column(name = "SERVICE_CODE")
  private String serviceCode;

  @Column(name = "EDITOR_TEXTUAL_RESULT_YN")
  private String editorTextualResultYn;

  @Column(name = "AUDIT_TRAIL_YN")
  private String auditTrailYn;

  @Column(name = "PRINT_RESULT_AT_SECTION_YN")
  private String printResultAtSectionYn;

  @Column(name = "PRINTER_FOR_URGENT_YN")
  private String printerForUrgentYn;

  @Column(name = "LABEL_GEN_DIRECT_REGN_YN")
  private String labelGenDirectRegnYn;

  @Column(name = "DEFAULT_SPECIMEN_NO")
  private Integer defaultSpecimenNo;

  @Column(name = "NEXT_SPECIMEN_NO")
  private Integer nextSpecimenNo;

  @Column(name = "LAST_NUM_DATE_TIME")
  private Date lastNumDateTime;

  @Column(name = "REPORT_ONLY_ON_COMP_YN")
  private String reportOnlyOnCompYn;

  @Column(name = "PRINT_PREV_RESULTS_YN")
  private String printPrevResultsYn;

  @Column(name = "TEST_REQUESTED_YN")
  private String testRequestedYn;

  @Column(name = "REQUEST_SLIP_YN")
  private String requestSlipYn;

  @Column(name = "CATEGORY_USED_YN")
  private String categoryUsedYn;

  @Column(name = "USE_NAME_ON_REP_FEATURE_YN")
  private String useNameOnRepFeatureYn;

  @Column(name = "USER_PRINT_CODE_YN")
  private String userPrintCodeYn;

  @Column(name = "MESSAGE_LINE")
  private String messageLine;

  @Column(name = "FOOTER_LINE_1")
  private String footerLine1;

  @Column(name = "FOOTER_LINE_2")
  private String footerLine2;

  @Column(name = "PRINT_URGENT_YN")
  private String printUrgentYn;

  @Column(name = "DIFF_COUNT")
  private Integer diffCount;

  @Column(name = "PERF_PHYSICIAN_ID")
  private String perfPhysicianId;

  @Column(name = "AUTO_GEN_CATEGORY_YN")
  private String autoGenCategoryYn;

  @Column(name = "PRINT_BUILD_CLIN_HIST_YN")
  private String printBuildClinHistYn;

  @Column(name = "REPORT_ENTIRE_SPEC_YN")
  private String reportEntireSpecYn;

  @Column(name = "DISPOSE_PERIOD")
  private Integer disposePeriod;

  @Column(name = "PRINT_GROSS_TEXT_YN")
  private String printGrossTextYn;

  @Column(name = "PRINT_PENDING_FOR_PROFILE_YN")
  private String printPendingForProfileYn;

  @Column(name = "LEGEND_FOR_PENDING")
  private String legendForPending;

  @Column(name = "ALLOW_TASK_FOR_SLIDES_YN")
  private String allowTaskForSlidesYn;

  @Column(name = "RESULT_PRINT_ERROR_ALERT_YN")
  private String resultPrintErrorAlertYn;

  @Column(name = "PRINT_DISCH_PAT_RESULT_YN")
  private String printDischPatResultYn;

  @Column(name = "PRINT_INPATIENT_YN")
  private String printInpatientYn;

  @Column(name = "PRINT_OUTPATIENT_YN")
  private String printOutpatientYn;

  @Column(name = "PRINT_REFERRAL_YN")
  private String printReferralYn;

  @Column(name = "PRINT_EXTERNAL_YN")
  private String printExternalYn;

  @Column(name = "PRINT_EMERGENCY_YN")
  private String printEmergencyYn;

  @Column(name = "REP_PRINT_FOR_DISCH_YN")
  private String repPrintForDischYn;

  @Column(name = "REP_INPATIENT_YN")
  private String repInpatientYn;

  @Column(name = "REP_OUTPATIENT_YN")
  private String repOutpatientYn;

  @Column(name = "REP_REFERRAL_YN")
  private String repReferralYn;

  @Column(name = "REP_EXTERNAL_YN")
  private String repExternalYn;

  @Column(name = "REP_EMERGENCY_YN")
  private String repEmergencyYn;

  @Column(name = "FAX_FOR_DISCH_YN")
  private String faxForDischYn;

  @Column(name = "FAX_INPATIENT_YN")
  private String faxInpatientYn;

  @Column(name = "FAX_OUTPATIENT_YN")
  private String faxOutpatientYn;

  @Column(name = "FAX_REFERRAL_YN")
  private String faxReferralYn;

  @Column(name = "FAX_EXTERNAL_YN")
  private String faxExternalYn;

  @Column(name = "FAX_EMERGENCY_YN")
  private String faxEmergencyYn;

  @Column(name = "EMAIL_FOR_DISCH_YN")
  private String emailForDischYn;

  @Column(name = "EMAIL_INPATIENT_YN")
  private String emailInpatientYn;

  @Column(name = "EMAIL_OUTPATIENT_YN")
  private String emailOutpatientYn;

  @Column(name = "EMAIL_REFERRAL_YN")
  private String emailReferralYn;

  @Column(name = "EMAIL_EXTERNAL_YN")
  private String emailExternalYn;

  @Column(name = "EMAIL_EMERGENCY_YN")
  private String emailEmergencyYn;

  @Column(name = "ALLOW_DUPLICATE_TESTS_IN_REGN")
  private String allowDuplicateTestsInRegn;

  @Column(name = "CHK_UNIQ_SPEC_TYPE_IN_REGN_YN")
  private String chkUniqSpecTypeInRegnYn;

  @Column(name = "PRINT_MODIFIED_RESULTS_YN")
  private String printModifiedResultsYn;

  @Column(name = "PRINT_LEGENDS_FOR_RESULT_YN")
  private String printLegendsForResultYn;

  @Column(name = "PRINT_NUM_RESULT_TITLE_YN")
  private String printNumResultTitleYn;

  @Column(name = "TITLE_FOR_TEST")
  private String titleForTest;

  @Column(name = "TITLE_FOR_NUM_RESULT")
  private String titleForNumResult;

  @Column(name = "TITLE_FOR_TEST_UNITS")
  private String titleForTestUnits;

  @Column(name = "TITLE_FOR_RANGE_IND")
  private String titleForRangeInd;

  @Column(name = "TITLE_FOR_RESULT_RANGE")
  private String titleForResultRange;

  @Column(name = "LEGEND_FOR_PRE_RESULT")
  private String legendForPreResult;

  @Column(name = "PRINT_SPEC_LABEL_ALWAYS")
  private String printSpecLabelAlways;

  @Column(name = "ADDED_BY_ID")
  private String addedById;

  @Column(name = "ADDED_DATE")
  private Date addedDate;

  @Column(name = "MODIFIED_BY_ID")
  private String modifiedById;

  @Column(name = "MODIFIED_DATE")
  private Date modifiedDate;

  @Column(name = "ADDED_AT_WS_NO")
  private String addedAtWsNo;

  @Column(name = "ADDED_FACILITY_ID")
  private String addedFacilityId;

  @Column(name = "MODIFIED_AT_WS_NO")
  private String modifiedAtWsNo;

  @Column(name = "MODIFIED_FACILITY_ID")
  private String modifiedFacilityId;

  @Column(name = "FOOTER_LINE_3")
  private String footerLine3;

  @Column(name = "IMAGE_FILE_HOME_IDR")
  private String imageFileHomeIdr;

  @Column(name = "IMAGE_PRINT_IND")
  private String imagePrintInd;

  @Column(name = "USERID_FOR_RESULT_AUTO_RELEASE")
  private String useridForResultAutoRelease;

  @Column(name = "DEPT_LOCATION")
  private String deptLocation;

  @Column(name = "PRINT_TEST_METHOD_YN")
  private String printTestMethodYn;

  @Column(name = "PRINT_NOTIFY_TEXT_YN")
  private String printNotifyTextYn;

  @Column(name = "RESTRICT_GROSS_SAMPLE_CONS_YN")
  private String restrictGrossSampleConsYn;

  @Column(name = "NOTIFY_TEXT_TO_CA_YN")
  private String notifyTextToCaYn;

  @Column(name = "SPECIMEN_LOCK_YN")
  private String specimenLockYn;

  @Column(name = "ENABLE_SLIDE_IMG_YN")
  private String enableSlideImgYn;

}
