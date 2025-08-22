package com.acknowledge.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the RL_RETIC_RESULT_HDR table.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RETIC_RESULT_HDR")
public class RlReticResultHdr {

    @Id
    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SPEC_REGD_DATE_TIME")
    private Date specRegdDateTime;

    @Column(name = "CANCELLED_YN")
    private String cancelledYn;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;

}