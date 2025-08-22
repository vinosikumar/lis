package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entity class representing the RL_SNOMED_CODE table.
 */
@Entity
@Data
@Table(name = "RL_SNOMED_CODE")
public class RlSnomedCode {

    @Id
    @Column(name = "SNOMED_CODE", nullable = false)
    private String snomedCode;

    @Column(name = "DESCRIPTION_1")
    private String description1;

    @Column(name = "DESCRIPTION_2")
    private String description2;

    @Column(name = "DESCRIPTION_3")
    private String description3;

    @Column(name = "DESCRIPTION_4")
    private String description4;

    @Column(name = "DESCRIPTION_5")
    private String description5;

    @Column(name = "SNOMED_MARKER_CODE")
    private String snomedMarkerCode;

    @Column(name = "PRINT_YN")
    private String printYn;

    @Column(name = "PRINT_CODE_YN")
    private String printCodeYn;

    @Column(name = "OP_PRINT_YN")
    private String opPrintYn;

    @Column(name = "OLD_SNOMED_CODE")
    private String oldSnomedCode;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "TERM_SET_ID")
    private String termSetId;

}