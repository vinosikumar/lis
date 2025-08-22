package com.order.model.compositekeys;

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
public class ClinicalTextCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "CLINICAL_TEXT_CODE", length = 5, nullable = false)
    private String clinicalTextCode;

    @Column(name = "SECTION_CODE", length = 1, nullable = false)
    private String sectionCode;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClinicalTextCodeId that = (ClinicalTextCodeId) o;
        return Objects.equals(clinicalTextCode, that.clinicalTextCode) &&
                Objects.equals(sectionCode, that.sectionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clinicalTextCode, sectionCode);
    }
}
