package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_DUP_TEST_INSERT table.
 */
@Entity
@Data
@RequiredArgsConstructor
@Table(name = "RL_DUP_TEST_INSERT")
public class RlDuplicateTestInsert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GROUP_SEQ_NO")
    private Long groupSeqNo;

    @Column(name = "OPERATING_FACILITY_ID", length = 255)
    private String operatingFacilityId;

    @Column(name = "SESSION_ID", length = 255)
    private String sessionId;

    @Column(name = "SPECIMEN_NO", length = 255)
    private String specimenNo;

    @Column(name = "PATIENT_ID", length = 255)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", length = 255)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 255)
    private String testCode;

    @Column(name = "SECTION_CODE", length = 255)
    private String sectionCode;

    @Column(name = "TEST_SEQ_NO")
    private Long testSeqNo;

    @Column(name = "TRN_DATE_TIME", length = 255)
    private String trnDateTime;

    @Column(name = "ADDED_BY_ID", length = 255)
    private String addedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 255)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 255)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 255)
    private String modifiedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 255)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 255)
    private String modifiedFacilityId;

    @Column(name = "AVL_GROUP_TEST_CODE", length = 255)
    private String avlGroupTestCode;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 255)
    private String dataLifeCycleFlag;
}
