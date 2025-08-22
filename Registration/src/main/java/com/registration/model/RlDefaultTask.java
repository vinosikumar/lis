package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_DEFAULT_TASKS")
public class RlDefaultTask {
    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "TASK_CODE")
    private String taskCode;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "SEQ_NO")
    private Long seqNo;

    @Column(name = "TASK_INDICATOR")
    private String taskIndicator;

    @Column(name = "ANATOMY_SITE_CODE")
    private String anatomySiteCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "SLIDE_LEVEL_CODE")
    private String slideLevelCode;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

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
}
