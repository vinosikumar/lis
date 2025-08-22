package com.result.dto;

import com.result.model.RlTestResult;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

@UtilityClass
public class SlrTestResultMapper {

    public void toEntity(InvestigationResultDTO dto , RlTestResult entity) {
        if(dto == null) return;

        entity.setTestMethodCode(dto.getTestMethodCode());
        entity.setStatus(dto.getStatus());
        entity.setNumericResult(setNullIfStringIsBlank(dto.getNumericResult()));
        entity.setNumericPrefix(setNullIfStringIsBlank(dto.getNumericPrefix()));
        entity.setAddWorkCount(dto.getAddWorkCount());

        entity.setResultCommentCode1(setNullIfStringIsBlank(dto.getResultCommentCode1()));
        entity.setResultCommentCode2(setNullIfStringIsBlank(dto.getResultCommentCode2()));
        entity.setResultCommentCode3(setNullIfStringIsBlank(dto.getResultCommentCode3()));
        entity.setResultCommentCode4(setNullIfStringIsBlank(dto.getResultCommentCode4()));

        entity.setResultCommentDesc1(setNullIfStringIsBlank(dto.getResultCommentDesc1()));
        entity.setResultCommentDesc2(setNullIfStringIsBlank(dto.getResultCommentDesc2()));
        entity.setResultCommentDesc3(setNullIfStringIsBlank(dto.getResultCommentDesc3()));
        entity.setResultCommentDesc4(setNullIfStringIsBlank(dto.getResultCommentDesc4()));

        entity.setPathStatus(dto.getPathStatus());
        entity.setMarkedPathStatus(dto.getMarkedPathStatus());
        entity.setReviewMarkedUserId(dto.getReviewMarkedUserId());
        entity.setReviewMarkedDate(dto.getReviewMarkedDate());
        entity.setMdroYn(dto.getMdroYn());
        entity.setHideResultComments(dto.getHideResultComment());

    }

    private String setNullIfStringIsBlank(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
