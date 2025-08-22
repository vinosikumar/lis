package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_ALLOWABLE_COMMENT_CODE table.
 */
@Entity
@Data
@RequiredArgsConstructor
@Table(name = "RL_ALLOWABLE_COMMENT_CODE")
public class RlAllowableCommentCode {

    @Id
    @Column(name = "ALLOWABLE_COMMENT_CODE", nullable = false)
    private String allowableCommentCode;

    @Column(name = "TEST_CODE", nullable = false)
    private String testCode;

    @Column(name = "PROMPT_COMMENT_YN")
    private String promptCommentYn;

    @Column(name = "SERIAL_NO")
    private Integer serialNo;

    @Column(name = "REVIEW_YN")
    private String reviewYn;

    @Column(name = "REFLEX_TEXT_CODE")
    private String reflexTextCode;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "NOTIFY_YN")
    private String notifyYn;

    @Column(name = "MDRO_YN")
    private String mdroYn;

}
