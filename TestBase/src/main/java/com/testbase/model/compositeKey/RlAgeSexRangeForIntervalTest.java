package com.testbase.model.compositeKey;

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
public class RlAgeSexRangeForIntervalTest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TEST_CODE", length = 50)
    private String testCode;

    @Column(name = "TEST_METHOD_CODE", length = 30)
    private String testMethodCode;

    @Column(name = "SEQ_NO", length = 30)
    private String seqNo;

    @Column(name = "SEX", length = 10)
    private String sex;

    @Column(name = "CALC_MIN_AGE_IN_DAYS")
    private Integer calcMinAgeInDays;

    @Column(name = "CALC_MAX_AGE_IN_DAYS")
    private Integer calcMaxAgeInDays;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RlAgeSexRangeForIntervalTest that = (RlAgeSexRangeForIntervalTest) o;
        return Objects.equals(testCode, that.testCode) &&
                Objects.equals(testMethodCode, that.testMethodCode) &&
                Objects.equals(seqNo, that.seqNo)&&
                Objects.equals(sex, that.sex) &&
                Objects.equals(calcMinAgeInDays, that.calcMinAgeInDays) &&
                Objects.equals(calcMaxAgeInDays, that.calcMaxAgeInDays);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testCode, testMethodCode, seqNo, sex, calcMinAgeInDays, calcMaxAgeInDays);
    }
}
