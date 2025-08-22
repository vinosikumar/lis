package com.registration.model;

import com.registration.model.compositekeys.RlReticResultHdrId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_RETIC_RESULT_HDR")
public class RlReticResultHdr {

    @EmbeddedId
    private RlReticResultHdrId id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SPEC_REGD_DATE_TIME")
    private Date specRegdDateTime;

    @Column(name = "CANCELLED_YN")
    private String cancelledYn;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;

}