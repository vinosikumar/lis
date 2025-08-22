package com.result.model;

import com.result.model.compositekeys.RlTemplateResultDetailId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "RL_TEMPLATE_RESULT_DETAIL")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RlTemplateResultDetail {


    @EmbeddedId
    private RlTemplateResultDetailId id;

    @Column(name = "DATA_ITEM_TEXT", length = 4000)
    private String dataItemText;

    @Column(name = "ADDED_BY_ID", nullable = false, length = 30)
    private String addedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", nullable = false, length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;


}
