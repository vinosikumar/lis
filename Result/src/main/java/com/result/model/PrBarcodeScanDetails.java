package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import com.result.model.compositekeys.PrBarcodeScanDetailsId;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "PR_BARCODE_SCAN_DETAILS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrBarcodeScanDetails {

    @EmbeddedId
    private PrBarcodeScanDetailsId id;

    @Column(name = "PATIENT_ID", length = 100)
    private String patientId;

    @Column(name = "ENCOUNTER_ID")
    private String encounterId;

    @Column(name = "SPECIALITY_CODE", length = 10)
    private String specialityCode;

    @Column(name = "PATIENT_CLASS", length = 4)
    private String patientClass;

    @Column(name = "ORDER_ID", length = 100)
    private String orderId;

    @Column(name = "ORDER_LINE_NO")
    private String orderLineNo;

    @Column(name = "ITEM_CODE", length = 50)
    private String itemCode;

    @Column(name = "BATCH_ID", length = 50)
    private String batchId;

    @Column(name = "UNIT_NO", length = 100)
    private String unitNo;

    @Column(name = "SPECIMEN_NO", length = 100)
    private String specimenNo;

    @Column(name = "REASON_CODE", length = 10)
    private String reasonCode;

    @Column(name = "REASON_REMARKS", length = 1000)
    private String reasonRemarks;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;
}
