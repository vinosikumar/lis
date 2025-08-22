package com.result.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_RETIC_RESULT_HDR")
public class RLReticResultHdr {

    @Id
    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "PATIENT_ID", length = 20, nullable = false)
    private String patientId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SPEC_REGD_DATE_TIME")
    private Date specRegdDateTime;

    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
//@Table(name = "RL_RETIC_REF_HDR")
//public class RLReticRefHdr {
//
//    @Id
//    @Column(name = "ID", length = 30, nullable = false)
//    private Long id;
//
//    @Column(name = "RETIC_TEST_CODE", length = 10, nullable = false)
//    private String reticTestCode;
//
//    @Column(name = "RBC_TEST_CODE", length = 10, nullable = false)
//    private String rbcTestCode;
//
//    @Column(name = "KEY_RETIC", length = 1, nullable = false)
//    private String keyRetic;
//
//    @Column(name = "KEY_RBC", length = 1, nullable = false)
//    private String keyRbc;
//
//    @Column(name = "PRINT_RESULT_FLAG", length = 1, nullable = false)
//    private String printResultFlag;
//
//    @Column(name = "ADDED_BY_ID", length = 30)
//    private String addedById;
//
//    @Column(name = "MODIFIED_BY_ID", length = 30)
//    private String modifiedById;
//
//    @Temporal(TemporalType.TIMESTAMP)
//    @Column(name = "ADDED_DATE")
//    private Date addedDate;
//
//    @Temporal(TemporalType.TIMESTAMP)
//    @Column(name = "MODIFIED_DATE")
//    private Date modifiedDate;
//
//    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
//    private String addedAtWsNo;
//
//    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
//    private String addedFacilityId;
//
//    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
//    private String modifiedAtWsNo;
//
//    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
//    private String modifiedFacilityId;
//
//    @Column(name = "STATUS", length = 1)
//    private String status;
//}
