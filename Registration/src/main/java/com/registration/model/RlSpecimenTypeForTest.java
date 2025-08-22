package com.registration.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "RL_SPECIMEN_TYPE_FOR_TEST")
public class RlSpecimenTypeForTest {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "VOLUME_UNIT")
    private String volumeUnit;

    @Column(name = "TEST_CODE")
    private String testCode;

    @Column(name = "SPECIMEN_TYPE_CODE")
    private String specimenTypeCode;

    @Column(name = "VOLUME")
    private Long volume;
} 