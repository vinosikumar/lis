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
public class RlResultTextCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "SECTION_CODE", length = 1, nullable = false)
    private String sectionCode;

    @Column(name = "RESULT_TEXT_CODE", length = 5, nullable = false)
    private String resultTextCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlResultTextCodeId that = (RlResultTextCodeId) o;
        return Objects.equals(sectionCode, that.sectionCode) && Objects.equals(resultTextCode, that.resultTextCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sectionCode, resultTextCode);
    }
}
