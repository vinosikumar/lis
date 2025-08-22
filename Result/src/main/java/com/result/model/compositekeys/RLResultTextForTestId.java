package com.result.model.compositekeys;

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
public class RLResultTextForTestId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "RESULT_TEXT_CODE", length = 5)
    private String resultTextCode;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RLResultTextForTestId that = (RLResultTextForTestId) o;
        return Objects.equals(testCode, that.testCode) &&
                Objects.equals(resultTextCode, that.resultTextCode) &&
                Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCode, resultTextCode, sectionCode);
    }
}
