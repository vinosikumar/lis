package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "RL_BLOCKS_FOR_SAMPLE")
@Data
@NoArgsConstructor
public class RLBlocksForSample {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 255)
    private String facilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "SAMPLE_ID", length = 255)
    private String sampleId;

    @Column(name = "BLOCK_SEQ_NO")
    private Long blockSeqNo;

    @Column(name = "ALPHA_BLOCK_SEQ_NO", length = 50)
    private String alphaBlockSeqNo;

    @Column(name = "NO_OF_TISSUES")
    private Long noOfTissues;

    @Column(name = "REGROSSING_YN", length = 1)
    private String regrossingYn;

    @Column(name = "BLOCK_CONSUMED_YN", length = 1)
    private String blockConsumedYn;

    @Column(name = "BLOCK_DESCRIPTION", length = 255)
    private String blockDescription;

    @Column(name = "REGROSS_ID", length = 255)
    private String regrossId;

    @Column(name = "BLOCK_INDICATOR", length = 1)
    private String blockIndicator;

    @Column(name = "ADDED_BY_ID", length = 255)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 255)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 255)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 255)
    private String modifiedFacilityId;

    @Column(name = "DELETED_DATE_TIME")
    private LocalDateTime deletedDateTime;

    @Column(name = "DELETED_BY", length = 255)
    private String deletedBy;

    @Column(name = "DELETED_YN", length = 1)
    private String deletedYn;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}