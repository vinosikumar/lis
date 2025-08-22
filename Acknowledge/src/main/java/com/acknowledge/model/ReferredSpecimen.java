package com.acknowledge.model;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entity class representing the RL_REFERRED_SPECIMENS table
 */
@Entity
@Data
@Table(name = "RL_REFERRED_SPECIMENS")
public class ReferredSpecimen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 50)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", nullable = false, length = 50)
    private String patientId;

    @Column(name = "SECTION_CODE", nullable = false, length = 50)
    private String sectionCode;

    @Column(name = "REFERRED_LAB_CODE", length = 50)
    private String referredLabCode;

    @Column(name = "TEST_CODE", nullable = false, length = 50)
    private String testCode;

    @Column(name = "EXPECTED_DATE")
    private LocalDateTime expectedDate;

    @Column(name = "SENT_DATE")
    private LocalDateTime sentDate;

    @Column(name = "RECD_DATE")
    private LocalDateTime receivedDate;

    @Column(name = "GROUP_TEST_YN", length = 1)
    private String groupTestYn;

    @Column(name = "PROCESS_IN_HOUSE_YN", length = 1)
    private String processInHouseYn;

    @Column(name = "PROCESS_IN_HOUSE_DATE")
    private LocalDateTime processInHouseDate;

    @Column(name = "PROCESS_REMARKS", length = 255)
    private String processRemarks;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 50)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 50)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 50)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 50)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;

}
