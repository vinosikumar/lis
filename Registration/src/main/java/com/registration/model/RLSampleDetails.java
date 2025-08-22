package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "RL_SAMPLE_DETAILS")
@Data
@NoArgsConstructor
public class RLSampleDetails {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 255)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "SAMPLE_ID", length = 255)
    private String sampleId;

    @Column(name = "SECTION_CODE", length = 50)
    private String sectionCode;

    @Column(name = "TEST_CODE", length = 50)
    private String testCode;

    @Column(name = "SEQ_NO")
    private Long seqNo;

    @Column(name = "TISSUE_DESC_CODE", length = 50)
    private String tissueDescCode;

    @Column(name = "ANATOMY_SITE_CODE", length = 50)
    private String anatomySiteCode;

    @Column(name = "FIXATIVE_CODE", length = 50)
    private String fixativeCode;

    @Column(name = "ADEQUACY_CODE", length = 50)
    private String adequacyCode;

    @Column(name = "URGENCY_INDICATOR", length = 1)
    private String urgencyIndicator;

    @Column(name = "TECHNICIAN_ID", length = 255)
    private String technicianId;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "CANCEL_CODE", length = 50)
    private String cancelCode;

    @Column(name = "DISCONTINUE_YN", length = 1)
    private String discontinueYn;

    @Column(name = "SAMPLE_CONSUMED_YN", length = 1)
    private String sampleConsumedYn;

    @Column(name = "GROSSING_YN", length = 1)
    private String grossingYn;

    @Column(name = "SAMPLE_RECEIVED_BY", length = 255)
    private String sampleReceivedBy;

    @Column(name = "SAMPLE_COLL_DATE_TIME")
    private LocalDateTime sampleCollDateTime;

    @Column(name = "SAMPLE_PREPARED_BY", length = 255)
    private String samplePreparedBy;

    @Column(name = "ASSIGN_TO", length = 255)
    private String assignTo;

    @Column(name = "BLOCK_EXIST_YN", length = 1)
    private String blockExistYn;

    @Column(name = "SAMPLE_INDICATOR", length = 1)
    private String sampleIndicator;

    @Column(name = "REGROSSING_COUNTER")
    private Long regrossingCounter;

    @Column(name = "BILL_SAMPLE_TASK_YN", length = 1)
    private String billSampleTaskYn;

    @Column(name = "CANCELLED_BY", length = 255)
    private String cancelledBy;

    @Column(name = "CANCEL_DATE_TIME")
    private LocalDateTime cancelDateTime;

    @Column(name = "REGROSSING_YN", length = 1)
    private String regrossingYn;

    @Column(name = "GROSSING_DATE_TIME")
    private LocalDateTime grossingDateTime;

    @Column(name = "GROSSING_DONE_BY", length = 255)
    private String grossingDoneBy;

    @Column(name = "RE_GROSSING_DATE_TIME")
    private LocalDateTime reGrossingDateTime;

    @Column(name = "RE_GROSSING_DONE_BY", length = 255)
    private String reGrossingDoneBy;

    @Column(name = "NO_OF_CONTROL_SLIDES")
    private Long noOfControlSlides;

    @Column(name = "PREV_RE_GROSS_DTLS", length = 255)
    private String prevReGrossDtls;

    @Column(name = "DUMMY_SAMPLE_YN", length = 1)
    private String dummySampleYn;

    @Column(name = "NO_OF_BLOCKS_RECEIVED")
    private Long noOfBlocksReceived;

    @Column(name = "ANATOMY_SLIDE_NO", length = 255)
    private String anatomySlideNo;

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

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;

}
