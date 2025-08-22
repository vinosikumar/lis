package com.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "BT_PARAM_FOR_FACILITY")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BtParamForFacility {

    @Id
    @Column(name = "ID", nullable = false, length = 50)
    private Long id;

    @Column(name = "OPERATING_FACILITY_ID", nullable = false, length = 2)
    private String operatingFacilityId;

    @Column(name = "BL_INTERFACE_YN", length = 1)
    private String blInterfaceYn;

    @Column(name = "PERF_PHYS_IN_FOLIO_YN", length = 1)
    private String perfPhysInFolioYn;

    @Column(name = "DOC_TYPE_CODE", length = 6)
    private String docTypeCode;

    @Column(name = "BILL_XTESTS_FOR_INCOMP_UNIT_YN", length = 1)
    private String billXtestsForIncompUnitYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.DATE)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.DATE)
    private Date modifiedDate;

    @Column(name = "LICENCE_NO", length = 40)
    private String licenceNo;
}
