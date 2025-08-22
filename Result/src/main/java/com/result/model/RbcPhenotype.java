package com.result.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "BT_RBC_PHENOTYPE_CODE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RbcPhenotype {

    @Id
    @Column(name = "RBC_PHENOTYPE_CODE", length = 4, nullable = false)
    private String rbcPhenotypeCode;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "ADDED_BY_ID", length = 30, updatable = false)
    private String addedById;

    @Column(name = "ADDED_DATE", updatable = false)
    private LocalDateTime addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, updatable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, updatable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

}
