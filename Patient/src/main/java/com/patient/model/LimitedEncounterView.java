package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "RL_LIMITED_ENCOUNTER_VIEW")
public class LimitedEncounterView {

    @Id
    @Column(name = "ENCOUNTER_ID", nullable = false)
    private Long encounterId;

    @Column(name = "FACILITY_ID", length = 2)
    private String facilityId;

    @Column(name = "PATIENT_ID", length = 20)
    private String patientId;

    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "VISIT_ID")
    private Long visitId;

    @Column(name = "REGN_DATE_TIME")
    private Date regnDateTime;

    @Column(name = "ENCOUNTER_TYPE", length = 1)
    private String encounterType;

    @Column(name = "PATIENT_CLASS", length = 2)
    private String patientClass;

    @Column(name = "SOURCE_CODE", length = 4)
    private String sourceCode;

    @Column(name = "VST_ADM_TYPE_CODE", length = 2)
    private String vstAdmTypeCode;

    @Column(name = "PHYSICIAN_CODE", length = 15)
    private String physicianCode;
}
