package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "MP_EPISODE_TYPE_VW")
@Data
public class MpEpisodeTypeVw {

    @Id
    @Column(name = "SEQ_NO", nullable = false)
    private Long seqNo;

    @Column(name = "PATIENT_CLASS", length = 255)
    private String patientClass;

    @Column(name = "EPISODE_TYPE", length = 255)
    private String episodeType;

    @Column(name = "BL_EPISODE_TYPE", length = 255)
    private String blEpisodeType;

    @Column(name = "SHORT_DESC", length = 255)
    private String shortDesc;
}