package com.testbase.model;

import com.testbase.model.compositeKey.RlAgeSexRangeForIntervalTest;
import com.testbase.model.compositeKey.RlTestResultForId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_TEST_RESULT table.
 * <p>
 * This table is used to store test results for specimens.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_TEST_RESULT")
public class RlTestResult {

    @EmbeddedId
    private RlTestResultForId id;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "GROUP_SEQ_NO")
    private Long groupSeqNo;

    @Column(name = "TEST_SEQ_NO")
    private Long testSeqNo;

    @Column(name = "DELTA_FAIL_YN")
    private String deltaFail;

    @Column(name = "NUMERIC_PREFIX")
    private String numericPrefix;

    @Column(name = "NUMERIC_RESULT")
    private String numericResult;

    @Column(name = "RESULT_COMMENT_CODE1")
    private String resultCommentCode1;

    @Column(name = "RESULT_COMMENT_DESC1")
    private String resultCommentDesc1;

    @Column(name = "RESULT_COMMENT_CODE2")
    private String resultCommentCode2;

    @Column(name = "RESULT_COMMENT_DESC2")
    private String resultCommentDesc2;

    @Column(name = "RESULT_COMMENT_CODE3")
    private String resultCommentCode3;

    @Column(name = "RESULT_COMMENT_DESC3")
    private String resultCommentDesc3;

    @Column(name = "RESULT_COMMENT_CODE4")
    private String resultCommentCode4;

    @Column(name = "RESULT_COMMENT_DESC4")
    private String resultCommentDesc4;

    @Column(name = "TEST_UNITS")
    private String testUnits;

    @Column(name = "AGE_RANGE_LOW")
    private Long ageRangeLow;

    @Column(name = "AGE_RANGE_HIGH")
    private Long ageRangeHigh;

    @Column(name = "TEST_REF_RANGE_COMMENT")
    private String testRefRangeComment;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "TECH_STATUS")
    private String techStatus;

    @Column(name = "DELTA_STATUS")
    private String deltaStatus;

    @Column(name = "QLTY_STATUS")
    private String qltyStatus;

    @Column(name = "CMNT_STATUS")
    private String cmntStatus;

    @Column(name = "PATH_STATUS")
    private String pathStatus;

    @Column(name = "RSLT_STATUS")
    private String rsltStatus;

    @Column(name = "CANCELLED_YN")
    private String cancelled;

    @Column(name = "HIDE_RESULT_COMMENTS_YN")
    private String hideResultComments;

    @Column(name = "RULE_STATUS")
    private String ruleStatus;

    @Column(name = "RULE_PATH_REVIEW_TYPE")
    private String rulePathReviewType;

    @Column(name = "RELEASED_BY_ID")
    private String releasedById;

    @Column(name = "REVIEWED_BY_ID")
    private String reviewedById;

    @Column(name = "RELEASED_DATE")
    private Date releasedDate;

    @Column(name = "PIN_CODE")
    private String pinCode;

    @Column(name = "REVIEWED_DATE")
    private Date reviewedDate;

    @Column(name = "TECH_REVIEWED_BY")
    private String techReviewedBy;

    @Column(name = "TECH_REVIEWED_DATE")
    private Date techReviewedDate;

    @Column(name = "TECH_PIN_CODE")
    private String techPinCode;

    @Column(name = "ABNORMAL_REVIEWED_BY")
    private String abnormalReviewedBy;

    @Column(name = "ABNORMAL_REVIEWED_DATE")
    private Date abnormalReviewedDate;

    @Column(name = "ABNORMAL_PIN_CODE")
    private String abnormalPinCode;

    @Column(name = "NORMAL_REVIEWED_BY")
    private String normalReviewedBy;

    @Column(name = "NORMAL_REVIEWED_DATE")
    private Date normalReviewedDate;

    @Column(name = "NORMAL_PIN_CODE")
    private String normalPinCode;

    @Column(name = "WORKLIST_NAME")
    private String worklistName;

    @Column(name = "WORKLIST_DATE")
    private Date worklistDate;

    @Column(name = "WORKLIST_NO")
    private String worklistNo;

    @Column(name = "ADD_TO_WORKLIST_YN")
    private String addToWorklist;

    @Column(name = "ADD_WORK_COUNT")
    private Long addWorkCount;

    @Column(name = "HIGH_LOW_IND")
    private String highLowInd;

    @Column(name = "INSTRUMENT_CODE")
    private String instrumentCode;

    @Column(name = "SYSTEM_DEFINED_YN")
    private String systemDefined;

    @Column(name = "HIDE_TEST_YN")
    private String hideTest;

    @Column(name = "MODIFY_LOG_SEQ_NO")
    private Long modifyLogSeqNo;

    @Column(name = "MODIFIED_YN")
    private String modified;

    @Column(name = "DELTA_FAIL_VARIATION")
    private String deltaFailVariation;

    @Column(name = "RULE_CODE")
    private String ruleCode;

    @Column(name = "NUMERIC_RESULT_HIDE_YN")
    private String numericResultHide;

    @Column(name = "MARKED_TECH_STATUS")
    private String markedTechStatus;

    @Column(name = "MARKED_PATH_STATUS")
    private String markedPathStatus;

    @Column(name = "REVIEW_MARKED_USER_ID")
    private String reviewMarkedUserId;

    @Column(name = "REVIEW_MARKED_DATE")
    private Date reviewMarkedDate;

    @Column(name = "REFLEX_BEFORE_RELEASE_YN")
    private String reflexBeforeRelease;

    @Column(name = "REFLEX_MARKED_USER_ID")
    private String reflexMarkedUserId;

    @Column(name = "REFLEX_MARKED_DATE")
    private Date reflexMarkedDate;

    @Column(name = "SPEC_RULE_STATUS")
    private String specRuleStatus;

    @Column(name = "RESULT_RELEASE_TYPE_IND")
    private String resultReleaseTypeInd;

    @Column(name = "PROC_CODE_SCHEME")
    private String procCodeScheme;

    @Column(name = "PROC_CODE_RESULTED")
    private String procCodeResulted;

    @Column(name = "PRELIMINARY_RELEASE_YN")
    private String preliminaryRelease;

    @Column(name = "PRELIMINARY_RELEASE_IND")
    private String preliminaryReleaseInd;

    @Column(name = "RE_RUN_COUNT")
    private Long reRunCount;

    @Column(name = "LOW_VALUE_CRITICAL")
    private Long lowValueCritical;

    @Column(name = "HIGH_VALUE_CRITICAL")
    private Long highValueCritical;

    @Column(name = "CRITICAL_VALUE_YN")
    private String criticalValue;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "DONOR_SPECIMEN_YN")
    private String donorSpecimen;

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

    @Column(name = "TEST_METHOD_CODE")
    private String testMethodCode;

    @Column(name = "SUB_SECTION_CODE")
    private String subSectionCode;

    @Column(name = "SUB_SECTION_CODE_IND")
    private String subSectionCodeInd;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;

    @Column(name = "MDRO_YN")
    private String mDroYn;
}

