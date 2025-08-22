package com.first_review.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SM_MESSAGE_LANG_VW")
public class SmMessageLangVw {

    @Id
    @Column(name = "MESSAGE_REF", nullable = false, length = 30)
    private String messageRef;

    @Column(name = "MESSAGE_ID", length = 8)
    private String messageId;

    @Column(nullable = false)
    private Long languageId;

    @Column(name = "SEVERITY_LEVEL_SYSDEF", precision = 2, scale = 0)
    private Integer severityLevelSysdef;

    @Column(name = "MESSAGE_TEXT_SYSDEF", length = 100)
    private String messageTextSysdef;

    @Column(name = "EXPLAIN_TEXT_SYSDEF", length = 1000)
    private String explainTextSysdef;

    @Column(name = "SEVERITY_LEVEL", precision = 2, scale = 0)
    private Integer severityLevel;

    @Column(name = "MESSAGE_TEXT", length = 100)
    private String messageText;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;
}

