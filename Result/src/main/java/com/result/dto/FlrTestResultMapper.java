package com.result.dto;

import com.result.constant.Variables;
import com.result.model.RlTestResult;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@UtilityClass
public class FlrTestResultMapper {

    public void toEntity(InvestigationResultDTO dto , RlTestResult entity) {
        if(dto == null) return;

        entity.setStatus(dto.getStatus());
        entity.setNumericResult(setNullIfStringIsBlank(dto.getNumericResult()));
        entity.setNumericPrefix(setNullIfStringIsBlank(dto.getNumericPrefix()));

        entity.setResultCommentCode1(setNullIfStringIsBlank(dto.getResultCommentCode1()));
        entity.setResultCommentCode2(setNullIfStringIsBlank(dto.getResultCommentCode2()));
        entity.setResultCommentCode3(setNullIfStringIsBlank(dto.getResultCommentCode3()));
        entity.setResultCommentCode4(setNullIfStringIsBlank(dto.getResultCommentCode4()));

        entity.setResultCommentDesc1(setNullIfStringIsBlank(dto.getResultCommentDesc1()));
        entity.setResultCommentDesc2(setNullIfStringIsBlank(dto.getResultCommentDesc2()));
        entity.setResultCommentDesc3(setNullIfStringIsBlank(dto.getResultCommentDesc3()));
        entity.setResultCommentDesc4(setNullIfStringIsBlank(dto.getResultCommentDesc4()));



    }

    private String setNullIfStringIsBlank(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
