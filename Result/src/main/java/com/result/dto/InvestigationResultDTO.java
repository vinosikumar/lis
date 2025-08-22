package com.result.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.result.model.RlRequestHeader;
import com.result.model.RlTestCode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.function.Consumer;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestigationResultDTO {

    private String groupCode;
    private String testCode;
    private String status;
    private String numericPrefix;
    private String numericResult;
    private String resultCommentCode1;
    private String resultCommentCode2;
    private String resultCommentCode3;
    private String resultCommentCode4;
    private String resultCommentDesc1;
    private String resultCommentDesc2;
    private String resultCommentDesc3;
    private String resultCommentDesc4;
    private String numericPrefix0;
    private String numericResult0;
    private String resultCommentCode10;
    private String resultCommentCode20;
    private String resultCommentCode30;
    private String resultCommentCode40;
    private String resultCommentDesc10;
    private String resultCommentDesc20;
    private String resultCommentDesc30;
    private String resultCommentDesc40;
    private String resultReleaseTypeInd;
    private String ndSatYn;
    private String ndImageDate;
    private String markedPathStatus;
    private String pathReviewYn;
    private String rulePathReviewType;
    private String techPathReviewYn;
    private String deltaPathReviewYn;
    private String deltaOrgPathReviewYn;
    private String deltaCommPathReviewYn;
    private String qltyPathReviewYn;
    private String commentPathReviewYn;
    private String resultCommentPathReviewYn;
    private String ndSpecRulePathReviewYn;
    private String notifyYn;
    private String techStatus;
    private String deltaStatus;
    private String qltyStatus;
    private String cmntStatus;
    private String rsltStatus;
    private String specRuleStatus;
    private String ruleStatus;
    private String ndPreliminaryReleaseYn;
    private String ndPreliminaryReleaseInd;
    private String preliminaryRelease;
    private String preliminaryReleaseInd;
    private String pathStatus;
    private String deltaCheckYn;
    private String statisticsYn;
    private String reviewedById;
    private LocalDateTime reviewedDate;
    private String techReviewedBy;
    private LocalDateTime techReviewedDate;
    private String insertAbnormalReviewYn;
    private String insertNormalReviewYn;
    private int noOfDecimals;
    private int significantDigit;
    private String reviewMarkedUserId;
    private Date reviewMarkedDate;
    private String mdroYn;
    private String testMethodCode;
    private RlRequestHeader rlRequestHeader;
    private String modified;
    private Long modifyLogSeqNo;
    private String essentialYN;
    private String numResultYN;
    private String previousResultChangedYn;
    @JsonIgnore
    private RlTestCode rlTestCode;
    private Integer addWorkCount;
    private String ruleCode;
    private String hc;
    private String hideResultComment;
    @JsonProperty("vPathReviewYN")
    private String vPathReviewYN;
    @JsonProperty("vTechReviewYN")
    private String vTechReviewYN;
    private String markedTechStatus;
    private String reflexBeforeReleaseYn;
    private BigDecimal lowValueCritical;
    private BigDecimal highValueCritical;
    private String criticalValue;
    private String deltaFailVariation;
    private Boolean isDerivedFunction;
    private String calculatedNumericResult;

    public void setAllRuleStatus(Map<String, String> ruleStatusMap, InvestigationResultDTO investigationResultDTO, String callingFunction) {
        if("HOLD".equalsIgnoreCase(callingFunction)) return;
        setIfPresent(ruleStatusMap, "vTechStatus", investigationResultDTO::setTechStatus);
        setIfPresent(ruleStatusMap, "vDeltaStatus", investigationResultDTO::setDeltaStatus);
        setIfPresent(ruleStatusMap, "vCmntStatus", investigationResultDTO::setCmntStatus);
        setIfPresent(ruleStatusMap, "vRsltStatus", investigationResultDTO::setRsltStatus);
        setIfPresent(ruleStatusMap, "vQltyStatus", investigationResultDTO::setQltyStatus);
        setIfPresent(ruleStatusMap, "vDetailBlkStatus", investigationResultDTO::setStatus);
        setIfPresent(ruleStatusMap, "vPathStatus", investigationResultDTO::setPathStatus);
        setIfPresent(ruleStatusMap, "vRulePathReviewType", investigationResultDTO::setRulePathReviewType);
    }

    private void setIfPresent(Map<String, String> map, String key, Consumer<String> setter) {
        String value = map.get(key);
        if (value != null) {
            setter.accept(value);
        }
    }

	private List<RlTextResultDTO> rlTextResultDTOList;
}
