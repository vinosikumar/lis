package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "RL_ALLOWABLE_COMMENT_CODE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllowableCommentCode {

    @Id
    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "ALLOWABLE_COMMENT_CODE", length = 4, nullable = false)
    private String allowableCommentCode;

    @Column(name = "PROMPT_COMMENT_YN", length = 1)
    private String promptCommentYn;

    @Column(name = "SERIAL_NO")
    private Long serialNo;

    @Column(name = "REVIEW_YN", length = 1)
    private String reviewYn;

    @Column(name = "REFLEX_TEXT_CODE", length = 10)
    private String reflexTextCode;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "NOTIFY_YN", length = 1)
    private String notifyYn;

    @Column(name = "MDRO_YN", length = 1)
    private String mdroYn;

}
