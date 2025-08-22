package com.result.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_RESULT_ORGANISM")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultOrganism {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Column(name = "GROUP_TEST_CODE", length = 10, nullable = false)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "ORGANISM_CODE", length = 4, nullable = false)
    private String organismCode;

    @Column(name = "RESULT_COMMENT_CODE", length = 4)
    private String resultCommentCode;

    @Column(name = "RESULT_COMMENT_DESC", length = 40)
    private String resultCommentDesc;

    @Column(name = "ANTIBIOTIC_GROUP_CODE", length = 4)
    private String antibioticGroupCode;

    @Column(name = "HIDE_ORGANISM_YN", length = 1)
    private String hideOrganismYn;

    @Column(name = "ANATOMY_SITE_CODE", length = 4)
    private String anatomySiteCode;

    @Column(name = "MODIFY_LOG_SEQ_NO")
    private Long modifyLogSeqNo;

    @Column(name = "QUANTITATION", length = 10)
    private String quantitation;

    @Column(name = "QUANTITATION_UNIT", length = 4)
    private String quantitationUnit;

    @Column(name = "MEDIA_TYPE_CODE", length = 4)
    private String mediaTypeCode;

    @Column(name = "MAX_TEST_LINE_NO")
    private Long maxTestLineNo;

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

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "RESULT_RELEASE_TYPE_IND", length = 1)
    private String resultReleaseTypeInd;

    @Column(name = "SEQ_FOR_DUP_ORG")
    private Long seqForDupOrg;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;

}
