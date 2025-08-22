package com.acknowledge.model;

import com.acknowledge.model.compositekeys.RlSectionCtlDtlId;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "RL_SECTION_CTL_DTL")
public class RlSectionCtlDtl {

    @EmbeddedId
    private RlSectionCtlDtlId id;

    @Column(name = "SPECIMEN_PREFIX")
    private Integer specimenPrefix;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "LABEL_GEN_DIRECT_REGN_YN")
    private String labelGenDirectRegnYn;

    @Column(name = "DEFAULT_SPECIMEN_NO")
    private Integer defaultSpecimenNo;

    @Column(name = "NEXT_SPECIMEN_NO")
    private Integer nextSpecimenNo;

    @Column(name = "LAST_NUM_DATE_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastNumDateTime;

    @Column(name = "CONTACT_PERSON")
    private String contactPerson;

    @Column(name = "TEL_NUM")
    private String telNum;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

}

