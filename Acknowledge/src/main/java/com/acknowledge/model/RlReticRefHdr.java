package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_RETIC_REF_HDR table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RETIC_REF_HDR")
public class RlReticRefHdr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RETIC_TEST_CODE")
    private String reticTestCode;

    @Column(name = "RBC_TEST_CODE")
    private String rbcTestCode;

    @Column(name = "KEY_RETIC")
    private String keyRetic;

    @Column(name = "KEY_RBC")
    private String keyRbc;

    @Column(name = "PRINT_RESULT_FLAG")
    private String printResultFlag;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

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