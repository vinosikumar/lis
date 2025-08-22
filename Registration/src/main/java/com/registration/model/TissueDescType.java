package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_TISSUE_DESC_TYPE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TissueDescType {

    @Id
    @Column(name = "ID", nullable = false, length = 50)
    private Long id;

    @Column(name = "TISSUE_DESC_CODE", length = 4, nullable = false)
    private String tissueDescCode;

    @Column(name = "LONG_DESC", length = 40, nullable = false)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15, nullable = false)
    private String shortDesc;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "SNOMED_CODE", length = 20)
    private String snomedCode;
}
