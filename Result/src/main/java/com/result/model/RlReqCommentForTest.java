package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "RL_REQ_COMMENT_FOR_TEST")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlReqCommentForTest {

    @Id
    @Column(name = "TEST_CODE", nullable = false, length = 10)
    private String testCode;

    @Column(name = "REQUEST_COMMENT_CODE", nullable = false, length = 4)
    private String requestCommentCode;

    @Column(name = "ADDED_BY_ID", nullable = true, length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", nullable = true, length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;
}
