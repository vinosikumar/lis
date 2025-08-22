package com.user.model.compositeKeys;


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
public class SmReportForScyId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "MODULE_ID", nullable = false, length = 50)
    private String moduleId;

    @Column(name = "REPORT_ID", nullable = false, length = 50)
    private String reportId;

    @Column(name = "FACILITY_ID", nullable = false, length = 50)
    private String facilityId;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        SmReportForScyId that = (SmReportForScyId) o;
        return Objects.equals(moduleId, that.moduleId) && Objects.equals(reportId, that.reportId)
                && Objects.equals(facilityId, that.facilityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(moduleId, reportId, facilityId);
    }
}

