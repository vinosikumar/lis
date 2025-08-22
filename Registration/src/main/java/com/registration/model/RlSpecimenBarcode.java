package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_SPECIMEN_BARCODE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlSpecimenBarcode {

    @Id
    @Column(name = "ID", nullable = false, length = 2)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "TEST_CODE", length = 10)
    private String testCode;

    @Column(name = "BARCODE_NO", length = 20)
    private String barcodeNo;

    @Column(name = "SECTION_CODE", length = 1)
    private String sectionCode;

    @Column(name = "INST_CODE", length = 8)
    private String instCode;

    @Column(name = "SPECIMEN_TYPE_CODE", length = 15)
    private String specimenTypeCode;

    @Column(name = "PANEL_TEST_CODE", length = 10)
    private String panelTestCode;

    @Column(name = "ISOLATE_NO", length = 3)
    private String isolateNo;

    @Column(name = "SENT_YN", length = 1)
    private String sentYn;

    @Column(name = "LINK_SPEC_IND", length = 2)
    private String linkSpecInd;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
