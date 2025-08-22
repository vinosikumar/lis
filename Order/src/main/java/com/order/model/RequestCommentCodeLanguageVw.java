package com.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;


@Entity
@Table(name = "RL_REQST_COMMENT_CODE_LANG_VW")
@Data
public class RequestCommentCodeLanguageVw {


    @Id
    @Column(name = "REQUEST_COMMENT_CODE", length = 4, nullable = false)
    private String requestCommentCode;

    @Column(name = "SECTION_CODE", length = 1, nullable = true)
    private String sectionCode;

    @Column(name = "REQUEST_COMMENT", length = 40, nullable = true)
    private String requestComment;

    @Column(name = "LANGUAGE_ID", length = 2, nullable = true)
    private String languageId;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = true)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = true)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = true)
    private LocalDate addedDate;

    @Column(name = "MODIFIED_DATE", nullable = true)
    private LocalDate modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = true)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = true)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = true)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = true)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1, nullable = true)
    private String status;




}


