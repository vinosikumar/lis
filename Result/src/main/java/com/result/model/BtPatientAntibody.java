package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "BT_PATIENT_ANTIBODY")
public class BtPatientAntibody {

    @Id
    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "ANTIBODY_CODE")
    private String antibodyCode;

    @Column(name = "DONOR_ID")
    private String donorId;

    @Column(name = "LAST_REPORTED_DATE")
    private LocalDateTime lastReportedDate;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

}