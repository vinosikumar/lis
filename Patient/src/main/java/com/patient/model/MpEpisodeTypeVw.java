package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entity class for the MP_EPISODE_TYPE_VW table.
 */
@Entity
@Table(name = "MP_EPISODE_TYPE_VW")
@Data
public class MpEpisodeTypeVw {

    /**
     * Sequence number (Primary Key).
     */
    @Id
    @Column(name = "SEQ_NO", nullable = false)
    private Long seqNo;

    /**
     * Patient class.
     */
    @Column(name = "PATIENT_CLASS", length = 255)
    private String patientClass;

    /**
     * Episode type.
     */
    @Column(name = "EPISODE_TYPE", length = 255)
    private String episodeType;

    /**
     * BL episode type.
     */
    @Column(name = "BL_EPISODE_TYPE", length = 255)
    private String blEpisodeType;

    /**
     * Short description.
     */
    @Column(name = "SHORT_DESC", length = 255)
    private String shortDesc;
}

