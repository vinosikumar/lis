package com.testbase.model;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "RL_INTERVAL_TEST_DESC")
public class RlIntervalTestDesc {


    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "SEQ_NO", precision = 3, nullable = false)
    private Integer seqNo;

    @Column(name = "DESCRIPTION", length = 40)
    private String description;

    @Column(name = "DURATION_FOR_NEXT_SPECS", precision = 4, scale = 0)
    private Integer durationForNextSpecs;

    @Column(name = "DURATION_UNIT", length = 3)
    private String durationUnit;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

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
}

