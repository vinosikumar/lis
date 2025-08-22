package com.result.model;

import com.result.model.compositekeys.ResultOrganismDetailId;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RESULT_ORGANISM_DTL")
public class ResultOrganismDetail {

    @EmbeddedId
    private ResultOrganismDetailId id;

    @Column(name = "SENSITIVITY_IND", length = 1)
    private String sensitivityInd;

    @Column(name = "REPORT_YN", length = 1)
    private String reportYn;

    @Column(name = "MIC_RESULT", length = 10)
    private String micResult;

    @Column(name = "MIC_SIGN_BIT", length = 5)
    private String micSignBit;

    @Column(name = "MIC_UNITS", length = 15)
    private String micUnits;

    @Column(name = "SEQ_NO")
    private Long seqNo;

    @Column(name = "ZONE_SIZE")
    private Long zoneSize;

    @Column(name = "MODIFY_LOG_SEQ_NO")
    private Long modifyLogSeqNo;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "SUSCEPTIBILITY_VALIDITY_IND", length = 2)
    private String susceptibilityValidityInd;

    @Column(name = "FINAL_VALIDITY_IND", length = 2)
    private String finalValidityInd;

    @Column(name = "PRINT_MIC_VALUE_YN", length = 2)
    private String printMicValueYn;

    @Column(name = "MIC_SIGN", length = 2)
    private String micSign;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}