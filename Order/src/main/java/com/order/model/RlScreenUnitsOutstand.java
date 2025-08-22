package com.order.model;

import com.order.model.compositekeys.RlScreenUnitsOutstandId;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_SCREEN_UNITS_OUTSTAND")
public class RlScreenUnitsOutstand {

    @EmbeddedId
    private RlScreenUnitsOutstandId id;

    @Column(name = "PAT_DONOR_ID", length = 20)
    private String patDonorId;

    @Column(name = "BT_BD_INDICATOR", length = 4)
    private String btBdIndicator;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = false)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private LocalDate addedDate;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private LocalDate modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;
}
