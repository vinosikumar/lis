package com.registration.model;

import com.registration.model.compositekeys.RlPromptResultTextId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_PROMPT_RESULT_TEXT")
public class RlPromptResultText {

    @EmbeddedId
    private RlPromptResultTextId id;

    @Column(name = "SERIAL_NO", nullable = false)
    private Long serialNo;

    @Column(name = "REVIEW_YN", length = 1, nullable = false)
    private String reviewYn;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = false)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;
}
