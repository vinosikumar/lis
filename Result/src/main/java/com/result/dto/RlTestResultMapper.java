package com.result.dto;

import com.result.constant.Variables;
import com.result.model.RlTestResult;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@UtilityClass
public class RlTestResultMapper {

    public static void toEntity(InvestigationResultDTO dto, RlTestResult entity) {
        if (dto == null) return;

        entity.setNumericPrefix(dto.getNumericPrefix());
        entity.setNumericResult(dto.getNumericResult());

        entity.setResultCommentCode1(dto.getResultCommentCode1());
        entity.setResultCommentCode2(dto.getResultCommentCode2());
        entity.setResultCommentCode3(dto.getResultCommentCode3());
        entity.setResultCommentCode4(dto.getResultCommentCode4());

        entity.setResultCommentDesc1(dto.getResultCommentDesc1());
        entity.setResultCommentDesc2(dto.getResultCommentDesc2());
        entity.setResultCommentDesc3(dto.getResultCommentDesc3());
        entity.setResultCommentDesc4(dto.getResultCommentDesc4());

        entity.setStatus(dto.getStatus());
        entity.setTechStatus(dto.getTechStatus());
        entity.setDeltaStatus(dto.getDeltaStatus());
        entity.setQltyStatus(dto.getQltyStatus());
        entity.setCmntStatus(dto.getCmntStatus());
        entity.setRsltStatus(dto.getRsltStatus());
        entity.setRuleStatus(dto.getRuleStatus());
        entity.setRulePathReviewType(dto.getRulePathReviewType());
        entity.setPathStatus(dto.getPathStatus());
        entity.setReviewedById(dto.getReviewedById());
        entity.setTechReviewedBy(dto.getTechReviewedBy());

        entity.setMarkedPathStatus(dto.getMarkedPathStatus());
        entity.setResultReleaseTypeInd(dto.getResultReleaseTypeInd());
        entity.setReviewMarkedUserId(dto.getReviewMarkedUserId());

        entity.setPreliminaryRelease(dto.getPreliminaryRelease());
        entity.setPreliminaryReleaseInd(dto.getPreliminaryReleaseInd());
        entity.setSpecRuleStatus(dto.getSpecRuleStatus());
        //entity.setMdroYn(dto.getMdroYn());
        entity.setAddWorkCount(dto.getAddWorkCount());
        entity.setTestMethodCode(dto.getTestMethodCode());
    }

    private static Date toDate(LocalDateTime ldt) {
        return ldt == null ? null : Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

}
