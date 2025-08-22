package com.testbase.model.compositeKey;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class RLReferInTestCodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

}
