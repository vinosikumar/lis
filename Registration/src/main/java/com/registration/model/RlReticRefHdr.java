package com.registration.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "RL_RETIC_REF_HDR")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RlReticRefHdr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false, unique = true)
    private Long id;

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

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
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