package com.testbase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity representing the test result of a specimen.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlTestResultDTO {

        private String operatingFacilityId;
        private Long specimenNo;
        private String patientId;
        private String groupTestCode;
        private String testCode;
        private String sectionCode;
        private Long groupSeqNo;
        private Long testSeqNo;
        private String deltaFail;
        private String numericPrefix;
        private String numericResult;
        private String resultCommentCode1;
        private String resultCommentDesc1;
        private String resultCommentCode2;
        private String resultCommentDesc2;
        private String resultCommentCode3;
        private String resultCommentDesc3;
        private String resultCommentCode4;
        private String resultCommentDesc4;
        private String testUnits;
        private Long ageRangeLow;
        private Long ageRangeHigh;
        private String testRefRangeComment;
        private String status;
        private String techStatus;
        private String deltaStatus;
        private String qltyStatus;
        private String cmntStatus;
        private String pathStatus;
        private String rsltStatus;
        private String cancelled;
        private String hideResultComments;
        private String ruleStatus;
        private String rulePathReviewType;
        private String releasedById;
        private String reviewedById;
        private Date releasedDate;
        private String pinCode;
        private Date reviewedDate;
        private String techReviewedBy;
        private Date techReviewedDate;
        private String techPinCode;
        private String abnormalReviewedBy;
        private Date abnormalReviewedDate;
        private String abnormalPinCode;
        private String normalReviewedBy;
        private Date normalReviewedDate;
        private String normalPinCode;
        private String worklistName;
        private Date worklistDate;
        private String worklistNo;
        private String addToWorklist;
        private Long addWorkCount;
        private String highLowInd;
        private String instrumentCode;
        private String systemDefined;
        private String hideTest;
        private Long modifyLogSeqNo;
        private String modified;
        private String deltaFailVariation;
        private String ruleCode;
        private String numericResultHide;
        private String markedTechStatus;
        private String markedPathStatus;
        private String reviewMarkedUserId;
        private Date reviewMarkedDate;
        private String reflexBeforeRelease;
        private String reflexMarkedUserId;
        private Date reflexMarkedDate;
        private String specRuleStatus;
        private String resultReleaseTypeInd;
        private String procCodeScheme;
        private String procCodeResulted;
        private String preliminaryRelease;
        private String preliminaryReleaseInd;
        private Long reRunCount;
        private Long lowValueCritical;
        private String addedById;
        private Long highValueCritical;
        private String modifiedById;
        private String criticalValue;
        private Date addedDate;
        private String donorSpecimen;
        private Date modifiedDate;
        private String addedAtWsNo;
        private String addedFacilityId;
        private String modifiedAtWsNo;
        private String modifiedFacilityId;
        private String testMethodCode;
        private String subSectionCode;
        private String subSectionCodeInd;
        private String dataLifeCycleFlag;

}
