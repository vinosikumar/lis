package com.registration.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class AllowableCommentCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "ALLOWABLE_COMMENT_CODE", length = 4, nullable = false)
    private String allowableCommentCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AllowableCommentCodeId that = (AllowableCommentCodeId) o;
        return Objects.equals(testCode, that.testCode) && Objects.equals(allowableCommentCode, that.allowableCommentCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCode, allowableCommentCode);
    }
}
