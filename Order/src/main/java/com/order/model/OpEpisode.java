package com.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OP_EPISODE")
public class OpEpisode {

    @Id
    @Column(name = "PATIENT_ID", nullable = false, length = 60)
    private String patientId;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 6)
    private String operatingFacilityId;

    @Column(name = "EPISODE_TYPE", length = 1)
    private String episodeType;

    @Column(name = "EPISODE_ID", nullable = false, length = 22)
    private Long episodeId;

    @Column(name = "START_DATE", length = 7)
    private Date startDate;

    @Column(name = "END_DATE", length = 7)
    private Date endDate;

    @Column(name = "LAST_VISIT_ID", length = 22)
    private Long lastVisitId;

    @Column(name = "LAST_VISIT_DATE", length = 7)
    private Date lastVisitDate;

    @Column(name = "EPISODE_STATUS", length = 1)
    private String episodeStatus;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 90)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false, length = 7)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 90)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false, length = 7)
    private Date modifiedDate;

}
