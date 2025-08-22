package com.registration.model;

import com.registration.model.compositekeys.PatientReorderTestId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_PATIENT_REORDER_TEST")
public class PatientReorderTest {

    @EmbeddedId
    private PatientReorderTestId id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "TEST_DATE", nullable = true)
    private Date testDate;

    @Column(name = "ADDED_BY_ID", nullable = true, length = 30)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE", nullable = true)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", nullable = true, length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE", nullable = true)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;
}
