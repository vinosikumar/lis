package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_INFECTION_LIST_HDR")
public class RlInfectionListHdr {

	@Id
	@Column(name = "ID", nullable = false)
	private Long id;
	
    @Column(name = "SEQUENCE_NO", nullable = false)
    private Long sequenceNo;

    @Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
    private String operatingFacilityId;

    @Column(name = "SOURCE_TYPE", length = 1, nullable = false)
    private String sourceType;

    @Column(name = "SOURCE_CODE", length = 6, nullable = false)
    private String sourceCode;

    @Column(name = "ORGANISM_CODE", length = 4)
    private String organismCode;

    @Column(name = "ANTIBIOTIC_CODE", length = 4)
    private String antibioticCode;

    @Column(name = "SENSITIVITY_IND", length = 1)
    private String sensitivityInd;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;
}
