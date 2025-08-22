package com.registration.model;

import com.registration.model.compositekeys.RlDupTestInsertId;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_DUP_TEST_INSERT")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlDupTestInsert {

    @EmbeddedId
    private RlDupTestInsertId id;

    @Column(name = "SESSION_ID", nullable = false, length = 100)
    private String sessionId;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "GROUP_SEQ_NO")
    private Long groupSeqNo;

    @Column(name = "TEST_SEQ_NO")
    private Long testSeqNo;

    @Column(name = "TRN_DATE_TIME", nullable = false, length = 100)
    private String trnDateTime;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "AVL_GROUP_TEST_CODE", length = 20)
    private String avlGroupTestCode;
}
