package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RESULT_MODIFY_REASON")
public class RlResultModifyReason {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false)
	private Long id;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "GROUP_TEST_CODE")
    private String groupTestCode;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "REMARK_CODE")
    private String remarkCode;

    @Column(name = "REMARK_TEXT")
    private String remarkText;

    @Column(name = "RELEASED_BY")
    private String releasedBy;

    @Column(name = "RELEASED_DATE")
    private LocalDateTime releasedDate;

    @Column(name = "MODIFY_LOG_SEQ_NO")
    private Long modifyLogSeqNo;

    @Column(name = "MODIFY_COMPONENTS_IND")
    private String modifyComponentsInd;

    @Column(name = "PRINT_YN")
    private String printYn;

    @Column(name = "NUMERIC_PREFIX")
    private String numericPrefix;

    @Column(name = "NUMERIC_RESULT")
    private String numericResult;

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

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;

}