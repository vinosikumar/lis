package com.result.model;

import com.result.model.compositekeys.RlDeltaPercentageId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "RL_DELTA_PERCENTAGE")
public class RlDeltaPercentage {

    @EmbeddedId
    private RlDeltaPercentageId id;

    @Column(name = "SPECIMEN_DATE", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date specimenDate;

    @Column(name = "PREV_DELTA_RESULT", length = 15)
    private String prevDeltaResult;

    @Column(name = "RESULT_COMMENT_CODE1", length = 4)
    private String resultCommentCode1;

    @Column(name = "RESULT_COMMENT_CODE2", length = 4)
    private String resultCommentCode2;

    @Column(name = "RESULT_COMMENT_CODE3", length = 4)
    private String resultCommentCode3;

    @Column(name = "RESULT_COMMENT_CODE4", length = 4)
    private String resultCommentCode4;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;


}
