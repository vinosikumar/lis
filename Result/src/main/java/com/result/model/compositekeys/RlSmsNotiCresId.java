package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class RlSmsNotiCresId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "RELEASED_DATE_TIME")
    private LocalDateTime releasedDateTime;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "PRACTITIONER_ID")
    private String practitionerId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlSmsNotiCresId that = (RlSmsNotiCresId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(releasedDateTime, that.releasedDateTime) && Objects.equals(testCode, that.testCode) && Objects.equals(encounterId, that.encounterId) && Objects.equals(practitionerId, that.practitionerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, releasedDateTime, testCode, encounterId, practitionerId);
    }
}
