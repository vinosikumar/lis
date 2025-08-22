package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_SNOMED_CODE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlSnomedCode {

    @Id
    @Column(name = "SNOMED_CODE", length = 20, nullable = false)
    private String snomedCode;

    @Column(name = "DESCRIPTION_1", length = 300)
    private String description1;

    @Column(name = "DESCRIPTION_2", length = 40)
    private String description2;

    @Column(name = "DESCRIPTION_3", length = 40)
    private String description3;

    @Column(name = "DESCRIPTION_4", length = 40)
    private String description4;

    @Column(name = "DESCRIPTION_5", length = 40)
    private String description5;

    @Column(name = "SNOMED_MARKER_CODE", length = 1)
    private String snomedMarkerCode;

    @Column(name = "PRINT_YN", length = 1)
    private String printYn;

    @Column(name = "PRINT_CODE_YN", length = 1)
    private String printCodeYn;

    @Column(name = "OP_PRINT_YN", length = 1)
    private String opPrintYn;

    @Column(name = "OLD_SNOMED_CODE", length = 20)
    private String oldSnomedCode;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "TERM_SET_ID", length = 50)
    private String termSetId;
}
