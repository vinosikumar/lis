package com.registration.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class RlResultCommentCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "RESULT_COMMENT_CODE", length = 4, nullable = false)
    private String resultCommentCode;

    @Column(name = "SECTION_CODE", length = 1, nullable = false)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlResultCommentCodeId that = (RlResultCommentCodeId) o;
        return Objects.equals(resultCommentCode, that.resultCommentCode) && Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resultCommentCode, sectionCode);
    }
}
