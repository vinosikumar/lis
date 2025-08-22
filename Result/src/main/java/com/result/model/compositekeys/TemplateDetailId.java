package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
@Builder
public class TemplateDetailId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TEMPLATE_CODE", length = 10)
    @NotNull(message = "Template code is required")
    private String templateCode;

    @Column(name = "DATA_ITEM_SEQ")
    private Integer dataItemSeq;

    @Column(name = "DATA_ITEM_CODE", length = 5)
    private String dataItemCode;


@Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TemplateDetailId that = (TemplateDetailId) o;
        return Objects.equals(templateCode, that.templateCode) && Objects.equals(dataItemSeq, that.dataItemSeq) && Objects.equals(dataItemCode, that.dataItemCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(templateCode, dataItemSeq, dataItemCode);
    }

}