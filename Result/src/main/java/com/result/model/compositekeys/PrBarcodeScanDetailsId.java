package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class PrBarcodeScanDetailsId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "MODULE_ID", length = 5, nullable = false)
    private String moduleId;

    @Column(name = "FUNCTION_ID", length = 100, nullable = false)
    private String functionId;

    @Column(name = "SUB_FUNCTION_ID", length = 100)
    private String subFunctionId;

    @Column(name = "ENTRY_TYPE", length = 1)
    private String entryType;

    @Column(name = "ENTRY_DATE_TIME")
    private Date entryDateTime;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrBarcodeScanDetailsId that = (PrBarcodeScanDetailsId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) &&
                Objects.equals(moduleId, that.moduleId) &&
                Objects.equals(functionId, that.functionId) &&
                Objects.equals(subFunctionId, that.subFunctionId) &&
                Objects.equals(entryType, that.entryType) &&
                Objects.equals(entryDateTime, that.entryDateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, moduleId, functionId, subFunctionId, entryType, entryDateTime);
    }
}
