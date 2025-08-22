package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlTemplateResultDetailId implements Serializable {

    private static final long serialVersionUID = 1L;


    @Column(name = "SPECIMEN_NO", nullable = false, precision = 20, scale = 0)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", nullable = false, length = 10)
    private String groupTestCode;

    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "TEMPLATE_CODE", nullable = false, length = 10)
    private String templateCode;

    @Column(name = "DATA_ITEM_SEQ", nullable = false)
    private Integer dataItemSeq;

    @Column(name = "DATA_ITEM_CODE", nullable = false, length = 10)
    private String dataItemCode;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof RlTemplateResultDetailId))
            return false;
        RlTemplateResultDetailId that = (RlTemplateResultDetailId) o;
        return Objects.equals(specimenNo, that.specimenNo)
                && Objects.equals(patientId, that.patientId)  && Objects.equals(groupTestCode, that.groupTestCode) && Objects.equals(testCode, that.testCode)
                && Objects.equals(templateCode, that.templateCode) && Objects.equals(dataItemSeq, that.dataItemSeq) && Objects.equals(dataItemCode, that.dataItemCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(specimenNo, patientId, groupTestCode, testCode, templateCode, dataItemSeq, dataItemCode);
    }
}
